# Checklist de retroalimentación EP3 → correcciones implementadas

**Proyecto:** MachanStore  
**Profesor:** retroalimentación EP3 sobre el trabajo de Benjamín Tapia  
**Estado global:** correcciones principales implementadas y verificadas con pruebas automatizadas.

---

## 1. Resumen de cambios

| # | Observación del profesor | Estado | Solución implementada | Evidencia |
|---|---|---|---|---|
| 1 | El panel de administración no permite crear, editar ni eliminar productos. | ✅ Corregido | Se agregó la pestaña **Productos (CRUD)** en `Admin.jsx`, con alta, edición y eliminación. El backend ya exponía el CRUD; el frontend ahora lo consume con JWT. | `src/pages/Admin.jsx`, `src/context/CartContext.jsx`, `Admin.test.jsx`, `CartContext.test.jsx` |
| 2 | La clave JWT por defecto está en el repositorio y las instrucciones no exigen cambiarla. | ✅ Corregido | Se eliminó el valor por defecto: `secret: ${JWT_SECRET}`. El backend **no arranca** sin la variable. Se documenta cómo generarla. | `application.yml`, `application-test.yml`, README backend |
| 3 | No hay checkout con despacho ni opción de pago rechazado. | ✅ Corregido | Nueva página `/checkout` con dirección, comuna, método de pago y tarjeta. El backend simula aprobación/rechazo, calcula despacho y crea la boleta con estado de pago. | `Checkout.jsx`, `CrearBoletaRequest.java`, `PagoSimuladoService.java`, `BoletaService.java`, `Checkout.test.jsx`, `ApiIntegrationTest` |
| 4 | El usuario no almacena RUN ni dirección. | ✅ Corregido | `Usuario` ahora tiene `run` (único), `apellidos` y `direccion`. El registro y el panel admin los capturan y validan. | `Usuario.java`, `RegistroRequest.java`, `Registro.jsx`, `Admin.jsx`, `AuthService.java` |
| 5 | No existe ERS ni documentación formal. | ✅ Corregido | Se creó `docs/ERS.md` con alcance, requerimientos, modelo de datos, API, reglas y criterios de aceptación. | `docs/ERS.md` |
| 6 | Solo 7 commits, todos el mismo día; no se evidencia trabajo distribuido. | ✅ Publicado | Se publicaron **6 commits temáticos en el backend** y **7 en el frontend** (autor Benjamín Tapia). El historial quedó en `main` y las carpetas locales tienen `.git` sincronizado. William debe revisar y aportar al menos un commit propio de verificación/evidencia desde su cuenta. | Repositorios de GitHub; `docs/GUIA-COMMITS.md` |
| 7 | Cobertura frontend de 46% con solo 11 pruebas. | ✅ Mejorado | Se pasó a **54 pruebas**. Cobertura actual: **82,89% statements, 84,11% lines, 81,81% functions, 70,36% branches**. | `npm run coverage` |
| 8 | Faltan etiquetas semánticas y un `h1` en el panel de administración. | ✅ Corregido | `Admin` usa `h1`, `header`, `nav` con `aria-label`, `section` con `aria-labelledby`, `table` con `caption`. También se normalizaron `h1` en Carrito, Checkout y Registro. | `Admin.jsx`, `Carrito.jsx`, `Checkout.jsx`, `Registro.jsx`, `Admin.test.jsx` |
| 9 | El PUT borra campos cuando se omiten. | ✅ Corregido | `actualizarV1` y `actualizarV2` aplican actualización parcial: solo modifican campos no nulos. | `ProductoService.java`, `ApiIntegrationTest` |
| 10 | El registro debe validar RUN, apellidos y dirección. | ✅ Corregido | Validación de RUN chileno con dígito verificador (módulo 11) en backend y frontend; apellidos y dirección obligatorios con tamaños máximos. | `RunValidator.java`, `RegistroRequest.java`, `Registro.jsx`, `Registro.test.jsx`, `ApiIntegrationTest` |
| 11 | Se debe explicar el modelo de datos y la integración frontend-backend. | ✅ Preparado | `docs/ERS.md` incluye diagrama ER y `docs/GUIA-PRESENTACION.md` explica JWT, modelo y flujo de datos para la defensa. | `docs/ERS.md`, `docs/GUIA-PRESENTACION.md` |
| 12 | El refresh token no era un refresh real. | ✅ Corregido | Se distingue `tipo: access` / `tipo: refresh`. El refresh token solo se acepta en `POST /auth/refresh`; el filtro JWT rechaza refresh tokens en endpoints protegidos. Se rota el refresh en cada renovación. | `JwtService.java`, `JwtAuthenticationFilter.java`, `AuthService.java`, `AuthController.java`, `AuthContext.jsx`, `ApiIntegrationTest` |

---

## 2. Detalle técnico de las correcciones

### 2.1 JWT endurecido + refresh token
- `JwtService` firma con HMAC-SHA256 y agrega claims: `sub`, `nombre`, `rol`, `id`, `tipo`, `jti`, `iat`, `exp`.
- `tipo = access` (1 h) y `tipo = refresh` (24 h).
- `JwtAuthenticationFilter` solo autentica si `esTokenDeAcceso(token)`.
- `POST /api/v1/auth/refresh` es público, recibe `{ "refreshToken": "..." }` y devuelve un par nuevo.
- El frontend guarda `{ token, refreshToken }` y, si `/auth/me` responde 401, intenta renovar antes de cerrar sesión.
- Se eliminó el secreto por defecto; `application-test.yml` solo define una clave para pruebas.

**Pruebas relevantes:**
- `refreshEmiteNuevoToken`
- `accessTokenNoSeAceptaComoRefresh`
- `jwtContieneClaimsEsperados`
- `AuthContext.test.jsx` → restauración, refresh y logout.

### 2.2 Checkout con despacho y pago rechazado
- `CrearBoletaRequest` exige `direccionDespacho`, `comunaDespacho` y `metodoPago`.
- `PagoSimuladoService`:
  - `TRANSFERENCIA` → aprobado.
  - `TARJETA` válida → aprobado, salvo terminación `0000` o `4000000000000002`.
- `Boleta` guarda:
  - `direccionDespacho`, `comunaDespacho`, `costoDespacho`,
  - `metodoPago`, `estadoPago`, `tarjetaUltimos4`,
  - `stockDescontado`.
- `BoletaService` procesa el pago **antes** de tocar stock:
  - aprobado → descuenta stock y marca `PAGADA`;
  - rechazado → crea boleta `RECHAZADA` y **no descuenta stock**.
- Regla de despacho: gratis desde $50.000; si no, $4.990.
- Una boleta rechazada no puede reactivarse a `PAGADA`.

**Pruebas relevantes:**
- `pagoRechazadoNoDescuentaStock`
- `compraDescuentaStockYCreaBoleta`
- `Checkout.test.jsx`
- `CartContext.test.jsx` (payload completo y rechazo).

### 2.3 CRUD de productos en el panel admin
- Pestaña **Productos (CRUD)** con tabla, botón **Nuevo Producto**, **Editar** y **Eliminar**.
- Formulario con id/slug, nombre, nombre corto, precio, stock, categoría, distribuidor, imagen y descripción.
- El backend valida identificador único y bloquea eliminación de productos vendidos.

**Pruebas relevantes:**
- `Admin.test.jsx` (crear, editar, eliminar, validación de slug).
- `CartContext.test.jsx` (llamadas a la API de administración).

### 2.4 Datos personales del usuario
- `Usuario`: `apellidos`, `run` único, `direccion`.
- Registro público exige y valida esos campos.
- Panel admin permite ver/editar RUN, apellidos y dirección.
- `RunValidator` normaliza y valida el dígito verificador.

### 2.5 PUT parcial
- Antes, un `PUT` que omitía `nombreCorto`, `imagen` o `distribuidor` los dejaba en `null`.
- Ahora solo se actualizan los campos no nulos.
- Prueba: `actualizarProductoParcialConservaCampos`.

### 2.6 Pruebas y cobertura
| Suite | Antes | Ahora |
|---|---|---|
| Pruebas frontend | 11 | **54** |
| Cobertura statements | 46% | **82,89%** |
| Cobertura lines | — | **84,11%** |
| Cobertura functions | — | **81,81%** |
| Cobertura branches | — | **70,36%** |
| Pruebas backend | — | **42** |

Comandos:
```powershell
# Backend
$env:JWT_SECRET = "clave-de-pruebas-de-al-menos-32-bytes"
mvn test

# Frontend
npm test
npm run coverage
```

---

## 3. Pendientes reales (asignados a William)

Los siguientes puntos **no se pueden cerrar solo con código** y quedan asignados a William en `docs/PLAN-WILLIAM.md`:

- [ ] Ejecutar el flujo completo en su equipo y registrar evidencia.
- [ ] Revisar los commits publicados y aportar al menos un commit propio de verificación/evidencia desde su cuenta.
- [ ] Preparar su parte de la presentación (modelo de datos y demo de administración).
- [ ] Revisar Swagger y CORS en un entorno limpio.
- [ ] Grabar video de respaldo de la demo.

> **Importante:** no asignar tareas a Kevin Pérez Droguett; no participa en esta entrega.

---

## 4. Cómo demostrar que las correcciones funcionan

1. **Sin `JWT_SECRET`:** detener el backend y ejecutar sin la variable → debe fallar el arranque.
2. **Login:** `POST /api/v1/auth/login` → respuesta con `token`, `refreshToken`, `expiresInMs` y `refreshExpiresInMs`.
3. **Refresh:** enviar el `refreshToken` a `/auth/refresh` → nuevos tokens; enviar el `access token` → `401`.
4. **Registro:** intentar RUN inválido `18000004-9` → `400`; correo duplicado → `409`.
5. **Admin:** crear un producto, editarlo dejando campos vacíos y verificar que no se borran; eliminarlo.
6. **Checkout aprobado:** tarjeta `1234567890123456` → boleta `PAGADA`, stock descontado.
7. **Checkout rechazado:** tarjeta `4000000000000002` → boleta `RECHAZADA`, stock intacto.
8. **Órdenes:** el cliente ve solo sus boletas; el admin ve todas y el detalle con despacho y pago.
9. **Cobertura:** `npm run coverage` → por sobre los umbrales configurados.
