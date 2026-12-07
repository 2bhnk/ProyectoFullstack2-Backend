# Especificación de Requerimientos de Software (ERS)
## MachanStore — Proyecto Fullstack 2

| Campo | Valor |
|---|---|
| Proyecto | MachanStore (tienda de figuras de colección) |
| Asignatura | Fullstack 2 — Duoc UC |
| Integrantes | Benjamín Tapia, William Zamorano |
| Versión | 1.0 (posterior a retroalimentación EP3) |
| Fecha | Diciembre 2026 |
| Stack | React + Vite + Bootstrap / Spring Boot 3 + Spring Security + JPA + H2/MySQL |

---

## 1. Introducción

### 1.1 Propósito
Este documento formaliza los requerimientos funcionales y no funcionales del sistema MachanStore, sirviendo como referencia para el desarrollo, las pruebas, la mantención y la defensa del proyecto. Complementa la retroalimentación de la EP3 incorporando los puntos solicitados por el profesor: checkout con despacho y pago rechazado, datos personales del usuario (RUN, apellidos, dirección), CRUD de productos en el panel de administración, endurecimiento de JWT con refresh token, actualización parcial segura (PUT), pruebas automatizadas y documentación.

### 1.2 Alcance
MachanStore es una aplicación web fullstack compuesta por:

- **Frontend SPA** en React que consume una API REST.
- **Backend** en Spring Boot con autenticación JWT, autorización por roles, persistencia JPA y documentación OpenAPI/Swagger.
- **Base de datos** H2 en archivo para desarrollo y perfil MySQL para despliegue.
- **Pasarela de pago simulada** para demostrar pagos aprobados y rechazados sin integrar un proveedor real.

Quedan fuera del alcance: pagos reales, facturación electrónica, integración con logística externa, recuperación de contraseña por correo y aplicación móvil.

### 1.3 Definiciones
| Término | Significado |
|---|---|
| JWT | JSON Web Token firmado con HMAC-SHA256. |
| Access token | Token de corta vida (1 hora) usado en `Authorization: Bearer`. |
| Refresh token | Token de mayor vida (24 horas) usado solo para renovar la sesión. |
| Boleta / orden | Registro de una compra con sus detalles, despacho y estado de pago. |
| Stock | Unidades disponibles de un producto. |
| Rol | Perfil de autorización: `ADMIN`, `VENDEDOR`, `CLIENTE`. |

---

## 2. Descripción general del sistema

### 2.1 Contexto
El cliente navega el catálogo, agrega figuras al carrito, aplica cupones y finaliza la compra en un checkout donde ingresa dirección, comuna y datos de pago. El backend valida stock, calcula precios y descuentos, procesa el pago simulado, descuenta inventario solo si el pago se aprueba y registra la boleta. Los administradores gestionan productos, stock, usuarios y órdenes.

### 2.2 Usuarios y roles
| Rol | Capacidades |
|---|---|
| Visitante | Ver catálogo, detalle de producto, blog y contacto. Puede registrarse o iniciar sesión. |
| CLIENTE | Todo lo anterior + carrito, checkout, historial de sus boletas. |
| VENDEDOR | Ver productos y todas las órdenes. No administra usuarios ni productos. |
| ADMIN | Acceso total: CRUD de productos, stock, usuarios, órdenes y estados de boleta. |

### 2.3 Arquitectura
```text
React SPA (Vite, :5173)
  ├─ AuthContext  → login / registro / refresh / logout
  ├─ CartContext  → catálogo, carrito, cupones, checkout, CRUD admin
  └─ services/api → fetch + JWT Bearer
          │ HTTP JSON / CORS
          ▼
Spring Boot API (:8080)
  ├─ SecurityConfig + JwtAuthenticationFilter
  ├─ Controllers (/api/v1, /api/v2)
  ├─ Services (reglas de negocio y transacciones)
  ├─ Repositories (Spring Data JPA)
  └─ H2 archivo / MySQL
```

---

## 3. Requerimientos funcionales

### RF-01 Registro de clientes
El sistema debe permitir registrar un cliente con **nombre, apellidos, RUN, correo, contraseña y dirección**.
- El correo y el RUN deben ser únicos.
- El RUN debe validarse con formato `12345678-9` y dígito verificador (módulo 11).
- La contraseña se almacena con BCrypt.
- El rol se fuerza a `CLIENTE`; un registro no puede autoasignarse `ADMIN`.
- Al registrarse se devuelve una sesión con access token y refresh token.

### RF-02 Inicio de sesión
El sistema debe autenticar credenciales y devolver:
- `token` (access token, 1 hora),
- `refreshToken` (24 horas),
- `tokenType` = `Bearer`,
- datos públicos del usuario (`id`, `nombre`, `apellidos`, `run`, `email`, `direccion`, `rol`).

### RF-03 Renovación de sesión
El sistema debe permitir renovar la sesión mediante `POST /api/v1/auth/refresh` enviando el refresh token.
- Un access token **no** debe ser aceptado como refresh token.
- Un refresh token **no** debe autenticar endpoints protegidos.
- La respuesta incluye un nuevo access token y un refresh token rotado.
- Si el refresh token es inválido o expiró, se responde `401` y el frontend cierra la sesión.

### RF-04 Catálogo de productos
El sistema debe listar productos con precio, stock, imagen, distribuidor, categoría y descripción.
- `GET /api/v1/productos` entrega la versión básica.
- `GET /api/v2/productos` entrega estadísticas, categoría y `categoriaId`.
- El catálogo es público.

### RF-05 CRUD de productos (ADMIN)
El panel de administración debe permitir **crear, editar y eliminar** productos.
- Crear: identificador único (slug), nombre, nombre corto, precio, stock, imagen, distribuidor, categoría y descripción.
- Editar: actualización parcial segura; los campos omitidos conservan su valor.
- Eliminar: si el producto ya fue vendido, el backend responde `409` y no lo elimina.

### RF-06 Gestión de stock (ADMIN)
El administrador debe poder actualizar el stock por producto y restablecer el inventario base.
- El stock nunca puede ser negativo.
- La compra descuenta stock de forma transaccional.
- La cancelación de una boleta repone stock solo si este había sido descontado.

### RF-07 Carrito de compras
El cliente debe poder:
- agregar productos validando stock disponible,
- aumentar/disminuir cantidades,
- eliminar artículos y vaciar el carrito,
- aplicar cupones (`DUOC20` / correo `@duocuc.cl` = 20%, `PRIDE10` = 10%),
- ver subtotal, descuento, despacho estimado y total.

El carrito se persiste en `localStorage`; el backend es la fuente de verdad del stock y de los precios.

### RF-08 Checkout con despacho
Antes de confirmar la compra, el cliente debe ingresar:
- dirección de despacho (obligatoria),
- comuna de despacho (obligatoria),
- método de pago: `TARJETA` o `TRANSFERENCIA`.

Reglas de despacho:
- Envío gratis desde **$50.000**.
- Bajo ese monto, costo fijo de **$4.990**.

### RF-09 Pago simulado y pago rechazado
El sistema debe simular el resultado del pago:
- `TRANSFERENCIA` → aprobado.
- `TARJETA` con 16 dígitos → aprobado, salvo las tarjetas de prueba de rechazo.
- Tarjeta terminada en `0000` o número `4000000000000002` → **RECHAZADO**.
- Solo se guardan los últimos 4 dígitos de la tarjeta.

Si el pago es rechazado:
- la boleta queda en estado `RECHAZADA` y `estadoPago = RECHAZADO`,
- **no se descuenta stock**,
- la boleta no puede reactivarse a `PAGADA`; se debe crear una compra nueva.

### RF-10 Boletas y estados
El sistema debe registrar boletas con:
- cliente, fecha, subtotal, descuento, cupón, costo de despacho y total,
- dirección y comuna de despacho,
- método de pago, estado del pago y últimos 4 dígitos,
- detalle de productos (precio unitario, cantidad, subtotal),
- bandera `stockDescontado`.

Estados de boleta: `PAGADA`, `PENDIENTE`, `RECHAZADA`, `CANCELADA`.
Estados de pago: `APROBADO`, `RECHAZADO`, `PENDIENTE`.

### RF-11 Historial de órdenes
- `CLIENTE` ve solo sus boletas (`GET /api/v1/boletas/mis-boletas`).
- `ADMIN` y `VENDEDOR` ven todas (`GET /api/v1/boletas`).
- El detalle muestra productos, totales, despacho, método y estado del pago.

### RF-12 Administración de usuarios (ADMIN)
El administrador debe poder crear, editar y eliminar usuarios.
- No puede eliminarse a sí mismo ni degradar su propio rol.
- No se elimina un usuario con boletas asociadas (`409`).
- Los formularios incluyen nombre, apellidos, RUN, correo, dirección, contraseña y rol.

### RF-13 Documentación de la API
La API debe exponer Swagger UI en `/swagger-ui.html` y OpenAPI en `/v3/api-docs`, con ejemplos de autenticación Bearer.

---

## 4. Requerimientos no funcionales

| ID | Requerimiento | Criterio de aceptación |
|---|---|---|
| RNF-01 | Seguridad de credenciales | Contraseñas con BCrypt; nunca se devuelven en respuestas. |
| RNF-02 | Secreto JWT obligatorio | `JWT_SECRET` debe configurarse por variable de entorno; no existe valor por defecto en el repositorio. |
| RNF-03 | Vida de tokens | Access token 1 h; refresh token 24 h; refresh rotado en cada renovación. |
| RNF-04 | Autorización por rol | Endpoints de administración restringidos a `ADMIN`; órdenes globales a `ADMIN`/`VENDEDOR`. |
| RNF-05 | Validación | Bean Validation en DTOs y validaciones equivalentes en el frontend. |
| RNF-06 | Integridad transaccional | Compra y descuento de stock ocurren en una transacción; ante error no queda stock inconsistente. |
| RNF-07 | CORS | Orígenes configurables con `ALLOWED_ORIGINS`. |
| RNF-08 | Usabilidad | Mensajes de error claros, etiquetas accesibles, foco y semántica HTML (`h1`, `nav`, `section`, `table`). |
| RNF-09 | Mantenibilidad | Arquitectura por capas, DTOs, servicios y repositorios; documentación en `docs/`. |
| RNF-10 | Pruebas | Backend: 42 pruebas de integración. Frontend: 54 pruebas. Cobertura frontend ≥ 80% statements/lines. |
| RNF-11 | Portabilidad | H2 en archivo por defecto; perfil MySQL opcional. |

---

## 5. Modelo de datos

```mermaid
erDiagram
    USUARIO ||--o{ BOLETA : "realiza"
    BOLETA ||--|{ DETALLE_BOLETA : "contiene"
    PRODUCTO ||--o{ DETALLE_BOLETA : "se vende en"
    CATEGORIA ||--o{ PRODUCTO : "clasifica"

    USUARIO {
        Long id PK
        String nombre
        String apellidos
        String run UK
        String email UK
        String password
        String direccion
        Rol rol
    }

    PRODUCTO {
        String id PK
        String nombre
        String nombreCorto
        Long precio
        Integer stock
        Integer vendidos
        String imagen
        String distribuidor
        String descripcion
        Long categoria_id FK
    }

    CATEGORIA {
        Long id PK
        String nombre
    }

    BOLETA {
        Long id PK
        LocalDateTime fecha
        Long usuario_id FK
        Long subtotal
        Long descuento
        Long costoDespacho
        Long total
        String cupon
        EstadoBoleta estado
        EstadoPago estadoPago
        MetodoPago metodoPago
        String tarjetaUltimos4
        String direccionDespacho
        String comunaDespacho
        Boolean stockDescontado
    }

    DETALLE_BOLETA {
        Long id PK
        Long boleta_id FK
        String producto_id FK
        Integer cantidad
        Long precioUnitario
        Long subtotal
    }
```

### 5.1 Decisiones de modelo
- **Usuario** incorpora `apellidos`, `run` (único) y `direccion`, necesarios para despacho y para cumplir la retroalimentación.
- **Boleta** incorpora despacho (`direccionDespacho`, `comunaDespacho`, `costoDespacho`), pago (`metodoPago`, `estadoPago`, `tarjetaUltimos4`) y `stockDescontado` para evitar reponer stock inexistente.
- **DetalleBoleta** guarda el precio unitario al momento de la compra, de modo que un cambio posterior de precio no altera boletas históricas.
- Los estados se persisten como texto (`EnumType.STRING`) para legibilidad en la base de datos.

---

## 6. Reglas de negocio

1. El precio y el total siempre se calculan en el backend; el frontend nunca impone precios.
2. Los ítems repetidos del carrito se agrupan por producto.
3. No se puede comprar más unidades que el stock disponible ni superar 50 unidades por producto.
4. Un pago rechazado crea la boleta con estado `RECHAZADA` y no descuenta stock.
5. Una boleta `RECHAZADA` no puede pasar a `PAGADA`; requiere una compra nueva.
6. Una boleta `CANCELADA` no cambia de estado.
7. Al cancelar una boleta con `stockDescontado = true`, se repone el stock.
8. El envío es gratis desde $50.000; bajo ese monto cuesta $4.990.
9. Los cupones se validan en el backend; el porcentaje no se confía al cliente.
10. El RUN se normaliza a `12345678-9` antes de guardarse.
11. Un usuario con boletas no puede eliminarse.
12. El rol `CLIENTE` es el único permitido en el registro público.

---

## 7. API REST (resumen)

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| POST | `/api/v1/auth/registro` | Público | Registro con RUN, apellidos y dirección |
| POST | `/api/v1/auth/login` | Público | Login; devuelve access + refresh token |
| POST | `/api/v1/auth/refresh` | Público (requiere refresh token) | Renueva y rota tokens |
| GET | `/api/v1/auth/me` | Autenticado | Datos del usuario de la sesión |
| GET | `/api/v1/productos` | Público | Catálogo básico |
| POST/PUT/DELETE | `/api/v1/productos/{id}` | ADMIN | CRUD de productos |
| PUT | `/api/v1/productos/{id}/stock` | ADMIN | Actualiza stock (compatibilidad) |
| GET | `/api/v2/productos` | Público | Catálogo con categoría y estadísticas |
| GET | `/api/v1/categorias` | Público | Lista de categorías |
| POST | `/api/v1/boletas` | CLIENTE/ADMIN/VENDEDOR | Checkout con despacho y pago |
| GET | `/api/v1/boletas` | Autenticado (ADMIN/VENDEDOR ven todas) | Órdenes según rol |
| GET | `/api/v1/boletas/mis-boletas` | Autenticado | Órdenes propias |
| GET | `/api/v1/boletas/{id}` | Dueño o staff | Detalle de orden |
| PATCH | `/api/v1/boletas/{id}/estado` | ADMIN | Cambia estado de boleta |
| GET | `/api/v1/usuarios` | ADMIN | Lista usuarios |
| POST/PUT/DELETE | `/api/v1/usuarios/{id}` | ADMIN | CRUD de usuarios |

Documentación interactiva: `http://localhost:8080/swagger-ui.html`.

---

## 8. Criterios de aceptación y trazabilidad

| Requerimiento | Evidencia principal | Prueba |
|---|---|---|
| RF-01 Registro completo | `RegistroRequest.java`, `Registro.jsx` | `ApiIntegrationTest` (registro y validaciones), `Registro.test.jsx` |
| RF-02/03 JWT + refresh | `JwtService.java`, `AuthService.java`, `AuthContext.jsx` | `ApiIntegrationTest` (refresh, access token no sirve como refresh, claims), `AuthContext.test.jsx` |
| RF-05 CRUD productos | `Admin.jsx`, `ProductoService.java` | `Admin.test.jsx`, `ApiIntegrationTest` (CRUD y PUT parcial) |
| RF-08 Checkout despacho | `Checkout.jsx`, `CrearBoletaRequest.java` | `Checkout.test.jsx`, `ApiIntegrationTest` |
| RF-09 Pago rechazado | `PagoSimuladoService.java`, `BoletaService.java` | `ApiIntegrationTest.pagoRechazadoNoDescuentaStock`, `CartContext.test.jsx` |
| RF-10 Modelo boleta | `Boleta.java`, `BoletaResponse.java` | `ApiIntegrationTest` |
| RF-12 Usuarios | `UsuarioService.java`, `Admin.jsx` | `ApiIntegrationTest`, `Admin.test.jsx` |
| RNF-02 Secreto JWT | `application.yml` (`${JWT_SECRET}`) | Arranque falla sin variable; README documenta |
| RNF-10 Pruebas | Suites backend/frontend | 42 + 54 pruebas; cobertura frontend 82,89% statements |

---

## 9. Operación y configuración

### 9.1 Variables de entorno
| Variable | Obligatoria | Descripción |
|---|---|---|
| `JWT_SECRET` | Sí | Clave HMAC-SHA256 de al menos 32 bytes para firmar tokens. |
| `PORT` | No | Puerto del backend (por defecto 8080). |
| `SPRING_PROFILES_ACTIVE` | No | `dev` (H2) o `mysql`. |
| `ALLOWED_ORIGINS` | No | Orígenes permitidos para CORS. |
| `VITE_API_URL` | No | URL del backend usada por el frontend. |

### 9.2 Ejecución
```powershell
# Backend (PowerShell)
$env:JWT_SECRET = "<clave-de-al-menos-32-bytes>"
mvn spring-boot:run

# Frontend
npm install
npm run dev
```

### 9.3 Pruebas
```powershell
# Backend
$env:JWT_SECRET = "<clave-de-pruebas>"
mvn test

# Frontend
npm test
npm run coverage
```
