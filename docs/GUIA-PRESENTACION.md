# Guía de presentación y defensa — MachanStore

**Objetivo:** explicar con claridad la arquitectura, el modelo de datos, la seguridad JWT y la integración frontend-backend, y demostrar las correcciones de la EP3 en vivo.

**Duración objetivo:** 12–15 minutos + preguntas.

---

## 1. Guion sugerido (12 minutos)

| Minuto | Tema | Responsable sugerido |
|---|---|---|
| 0:00–1:30 | Contexto, problema y alcance | Benjamín |
| 1:30–3:30 | Arquitectura fullstack y tecnologías | Benjamín |
| 3:30–6:00 | JWT: access token, refresh token y roles | Benjamín |
| 6:00–8:00 | Modelo de datos y reglas de negocio | William |
| 8:00–9:00 | Integración frontend-backend | William |
| 9:00–13:00 | Demo en vivo (admin + cliente + checkout) | Ambos |
| 13:00–14:00 | Pruebas, cobertura y aprendizajes | Benjamín |
| 14:00–15:00 | Cierre y preguntas | Ambos |

---

## 2. Contexto en 30 segundos

> MachanStore es una tienda de figuras de colección. El frontend está hecho en React y consume una API REST en Spring Boot. La aplicación permite registrarse, iniciar sesión con JWT, navegar el catálogo, gestionar un carrito con cupones, pagar con despacho y revisar el historial de compras. Los administradores gestionan productos, stock y usuarios. El backend es la fuente de verdad de precios, stock y permisos.

---

## 3. Arquitectura

```text
┌──────────────────────────────┐        HTTPS/JSON        ┌──────────────────────────────┐
│ React SPA (Vite :5173)       │  ──────────────────────▶ │ Spring Boot API (:8080)      │
│                              │                          │                              │
│ AuthContext                  │  Authorization: Bearer   │ SecurityConfig               │
│ CartContext                  │  ──────────────────────▶ │ JwtAuthenticationFilter      │
│ services/api.js (fetch)      │                          │ Controllers → Services       │
│ React Router                 │  ◀────────────────────── │ Repositories → JPA           │
└──────────────────────────────┘        JSON + CORS       └──────────────┬───────────────┘
                                                                         │
                                                                         ▼
                                                              ┌─────────────────────┐
                                                              │ H2 archivo / MySQL  │
                                                              └─────────────────────┘
```

### Tecnologías
- **Frontend:** React 19, Vite, React Router, Bootstrap, Context API, Vitest + Testing Library.
- **Backend:** Java 17, Spring Boot 3.5, Spring Security, Spring Data JPA, Bean Validation, JJWT, Springdoc/OpenAPI.
- **Base de datos:** H2 en archivo (desarrollo) y perfil MySQL (despliegue).
- **Pruebas:** 42 pruebas de integración backend + 54 pruebas frontend.

---

## 4. JWT explicado para la defensa

### 4.1 ¿Qué es un JWT?
Un JWT es una cadena con tres partes separadas por puntos:

```text
eyJhbGciOiJIUzI1NiJ9 . eyJzdWIiOiJjbGllbnRlQG1hY2hhbi5jbCIsInJvbCI6IkNMSUVOVEUiLCJ0aXBvIjoiYWNjZXNzIn0 . firma
       header                              payload                                      signature
```

- **Header:** algoritmo (`HS256`) y tipo (`JWT`).
- **Payload (claims):** datos del usuario y metadatos.
- **Signature:** HMAC-SHA256 del header + payload usando `JWT_SECRET`.

Si alguien altera el payload, la firma deja de coincidir y el token se rechaza.

### 4.2 Claims que usa MachanStore
| Claim | Ejemplo | Para qué sirve |
|---|---|---|
| `sub` | `cliente@machanstore.cl` | Identifica al usuario. |
| `id` | `12` | Id interno del usuario. |
| `nombre` | `Cliente` | Mostrar nombre en el frontend. |
| `rol` | `CLIENTE` | Autorización por rol. |
| `tipo` | `access` / `refresh` | Evita usar un token por el otro. |
| `jti` | UUID | Identificador único del token. |
| `iat` | timestamp | Fecha de emisión. |
| `exp` | timestamp | Fecha de expiración. |

### 4.3 Access token vs refresh token
| | Access token | Refresh token |
|---|---|---|
| Vida | 1 hora | 24 horas |
| Uso | `Authorization: Bearer` en endpoints protegidos | Solo en `POST /api/v1/auth/refresh` |
| Si se filtra | Daño limitado a 1 hora | Permite renovar, por eso se rota |
| Autentica endpoints | Sí | **No** (el filtro exige `tipo = access`) |

### 4.4 Flujo de login y refresh

```mermaid
sequenceDiagram
    participant U as Usuario
    participant F as React
    participant B as Spring Boot
    participant DB as Base de datos

    U->>F: email + contraseña
    F->>B: POST /api/v1/auth/login
    B->>DB: buscar usuario + BCrypt
    DB-->>B: usuario válido
    B-->>F: access token + refresh token
    F->>F: guardar { token, refreshToken } en localStorage

    F->>B: GET /api/v1/auth/me (Bearer access)
    B->>B: validar firma, exp y tipo=access
    B-->>F: datos del usuario

    Note over F,B: El access token expira (1 h)
    F->>B: GET /api/v1/auth/me (Bearer vencido)
    B-->>F: 401
    F->>B: POST /api/v1/auth/refresh { refreshToken }
    B->>B: validar tipo=refresh y firma
    B-->>F: nuevo access token + refresh rotado
    F->>B: reintenta la petición con el token nuevo
```

### 4.5 Preguntas típicas del profesor
**¿Por qué no guardar la contraseña en el token?** Porque el JWT es legible por cualquiera (solo va firmado, no cifrado). Nunca se incluyen contraseñas ni datos sensibles.

**¿Por qué el secreto va en variable de entorno?** Si está en el repositorio, cualquiera puede firmar tokens válidos. `JWT_SECRET` obliga a configurarlo por entorno y el backend no arranca sin él.

**¿Qué pasa si roban un refresh token?** Tiene 24 h y se rota en cada renovación. En producción se recomendaría además revocación por usuario/dispositivo y cookies `HttpOnly`.

**¿401 vs 403?** `401` = no autenticado o token inválido/expirado. `403` = autenticado pero sin permiso para el recurso.

**¿Dónde se valida el rol?** En el backend con `@PreAuthorize` y reglas de `SecurityConfig`; el frontend solo oculta rutas como apoyo de UX. La autorización real siempre es del servidor.

**¿El frontend puede cambiar el precio?** No. El backend ignora el precio enviado y usa el de la base de datos.

---

## 5. Modelo de datos para explicar

```mermaid
erDiagram
    USUARIO ||--o{ BOLETA : realiza
    BOLETA ||--|{ DETALLE_BOLETA : contiene
    PRODUCTO ||--o{ DETALLE_BOLETA : aparece
    CATEGORIA ||--o{ PRODUCTO : clasifica
```

### Entidades clave
- **Usuario:** `id`, `nombre`, `apellidos`, `run` único, `email` único, `password` (BCrypt), `direccion`, `rol`.
- **Producto:** `id` (slug), `nombre`, `nombreCorto`, `precio`, `stock`, `vendidos`, `imagen`, `distribuidor`, `descripcion`, `categoria`.
- **Categoria:** `id`, `nombre`.
- **Boleta:** `id`, `fecha`, `usuario`, `subtotal`, `descuento`, `costoDespacho`, `total`, `cupon`, `estado`, `estadoPago`, `metodoPago`, `tarjetaUltimos4`, `direccionDespacho`, `comunaDespacho`, `stockDescontado`.
- **DetalleBoleta:** `id`, `boleta`, `producto`, `cantidad`, `precioUnitario`, `subtotal`.

### Decisiones que conviene defender
1. **`precioUnitario` en el detalle:** conserva el precio histórico aunque el producto cambie de precio.
2. **`stockDescontado` en la boleta:** evita reponer stock de una boleta rechazada o ya repuesta.
3. **`run` único:** evita duplicados de identidad.
4. **`direccion` en Usuario y en Boleta:** el usuario tiene una dirección habitual, pero cada boleta conserva la dirección usada en esa compra.
5. **Estados como enum string:** legibles y consistentes (`PAGADA`, `RECHAZADA`, `CANCELADA`).

---

## 6. Integración frontend-backend

### 6.1 Capa HTTP
`src/services/api.js` centraliza `fetch`, agrega `Content-Type`, adjunta `Authorization: Bearer` y traduce errores del backend a mensajes para el usuario.

### 6.2 Contextos
- **AuthContext:** login, registro, logout, restauración de sesión, refresh y CRUD de usuarios.
- **CartContext:** catálogo, carrito, cupones, checkout, stock y CRUD de productos.

### 6.3 Rutas protegidas
`App.jsx` usa `RutaProtegida`:
- sin sesión → `/login`;
- rol no permitido → `/`;
- mientras restaura la sesión → spinner.

### 6.4 Flujo de compra
```text
Producto → Carrito (localStorage)
        → Checkout (dirección, comuna, pago)
        → POST /api/v1/boletas
        → Backend valida stock, cupón, pago y despacho
        → Boleta PAGADA o RECHAZADA
        → Frontend recarga catálogo y muestra resultado
```

### 6.5 CORS
El backend permite `http://localhost:5173` y `http://127.0.0.1:5173` por defecto. Se puede configurar con `ALLOWED_ORIGINS`.

---

## 7. Demo en vivo (guion exacto)

### Preparación
```powershell
# Terminal 1 — Backend
cd ProyectoFullstack2-Backend-main
$env:JWT_SECRET = "machan-store-clave-local-de-al-menos-32-bytes-2026"
mvn spring-boot:run

# Terminal 2 — Frontend
cd ProyectoFullstack2-Frontend-main
npm run dev
```

Cuentas:
| Rol | Correo | Contraseña |
|---|---|---|
| ADMIN | `admin@machanstore.cl` | `admin123` |
| VENDEDOR | `vendedor@machanstore.cl` | `vendedor123` |
| CLIENTE | `cliente@machanstore.cl` | `cliente123` |

### Demo A — Administrador (4 min)
1. Login como admin.
2. **Admin → Productos (CRUD) → Nuevo Producto.**
3. Crear `figura-demo` con precio y stock.
4. Editar solo el nombre y guardar; mostrar que los demás campos siguen intactos.
5. Eliminar el producto.
6. **Inventario:** cambiar stock y guardar.
7. **Usuarios:** mostrar RUN, apellidos y dirección.

### Demo B — Cliente (5 min)
1. Cerrar sesión y registrarse con:
   - Nombre: `Demo`
   - Apellidos: `Cliente`
   - RUN: `18000001-1`
   - Correo: `demo.checkout@correo.cl`
   - Dirección: `Av. Providencia 1234, Santiago`
   - Contraseña: `secreto1`
2. Agregar dos figuras al carrito.
3. Aplicar cupón `DUOC20`.
4. Ir a **Finalizar Compra**.
5. Dirección `Av. Siempre Viva 742`, comuna `Santiago`.
6. Pagar con `1234567890123456` → **PAGADA**.
7. Repetir la compra con `4000000000000002` → **RECHAZADA**.
8. Abrir **Mis Pedidos** y mostrar:
   - estado de la boleta,
   - estado del pago,
   - método y últimos 4 dígitos,
   - dirección/comuna,
   - costo de despacho y total.

### Demo C — Seguridad (2 min)
1. En Swagger, llamar un endpoint protegido sin token → `401`.
2. Llamar con token de cliente un endpoint de admin → `403`.
3. Enviar un access token a `/auth/refresh` → `401` (no es refresh token).
4. Detener el backend y arrancarlo sin `JWT_SECRET` → falla el arranque.

---

## 8. Pruebas y resultados

```powershell
# Backend
$env:JWT_SECRET = "machan-store-clave-local-de-al-menos-32-bytes-2026"
mvn test
# Resultado: 42 pruebas, 0 fallos

# Frontend
npm test
npm run coverage
# Resultado: 54 pruebas, 0 fallos
# Cobertura: 82,89% statements / 84,11% lines / 81,81% functions / 70,36% branches
```

### Qué destacar
- Las pruebas de backend son de **integración** con `MockMvc` y base H2 de prueba.
- Se prueban roles, CORS, Swagger, compras, stock, refresh tokens y pagos rechazados.
- En frontend se prueban contextos, checkout, admin, registro y componentes.
- La cobertura subió desde 46% (EP3) a más de 82% en statements/lines.

---

## 9. Cierre sugerido

> "La EP3 nos mostró que teníamos una tienda funcional, pero con brechas de seguridad, de modelo y de experiencia de compra. En esta entrega cerramos esas brechas: JWT con refresh real y secreto obligatorio, datos personales completos, checkout con despacho y pago rechazado, CRUD de productos en el panel admin, actualización parcial segura y una suite de pruebas que supera el 80% de cobertura. La arquitectura mantiene al backend como fuente de verdad de precios, stock y permisos, y al frontend como una SPA que consume la API con tokens."

---

## 10. Errores que se deben evitar en la presentación

- No decir que el JWT está "encriptado": está **firmado**, no cifrado.
- No decir que el frontend "protege" la API: el frontend solo oculta rutas; la API autoriza.
- No mostrar el valor de `JWT_SECRET` en pantalla ni en el repositorio.
- No prometer pagos reales: es una **pasarela simulada**.
- No olvidar reiniciar el backend con la variable de entorno antes de la demo.
- No ejecutar la demo con datos de prueba incompletos: revisar que el catálogo haya cargado.
- No asignar ni mencionar tareas a Kevin; el equipo de esta entrega es Benjamín y William.

---

## 11. Checklist final antes de presentar

- [ ] Backend arranca con `JWT_SECRET` configurado.
- [ ] Frontend arranca y carga catálogo.
- [ ] Swagger abre en `/swagger-ui.html`.
- [ ] Las 42 pruebas backend pasan.
- [ ] Las 54 pruebas frontend pasan.
- [ ] La cobertura supera los umbrales.
- [ ] La demo de pago aprobado funciona.
- [ ] La demo de pago rechazado funciona y no descuenta stock.
- [ ] El video de respaldo está disponible.
- [ ] Benjamín y William se saben sus secciones.
