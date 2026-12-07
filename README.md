# MachanStore — Backend API

Backend REST de **MachanStore**, tienda de figuras de colección desarrollada para el proyecto Fullstack 2 de Duoc UC.

**Integrantes:** Benjamín Tapia · William Zamorano

> Este repositorio contiene **solo el backend**. El frontend está en:
> https://github.com/2bhnk/ProyectoFullstack2-Frontend

---

## 1. Tecnologías

| Capa | Tecnología |
|---|---|
| Lenguaje | Java 17 |
| Framework | Spring Boot 3.5 |
| Seguridad | Spring Security + JWT (JJWT 0.12.6) + BCrypt |
| Persistencia | Spring Data JPA / Hibernate |
| Base de datos | H2 en archivo (dev) · MySQL (perfil `mysql`) |
| Validación | Jakarta Bean Validation |
| Documentación | Springdoc OpenAPI / Swagger UI |
| Pruebas | JUnit 5 + MockMvc + H2 de prueba |

---

## 2. Requisitos previos

- **Java 17 o superior** (`java -version`).
- **Maven 3.9+** (`mvn -version`). Si no está instalado:
  - Windows: descargar desde https://maven.apache.org/download.cgi y agregar `bin` al `PATH`.
  - macOS/Linux: `brew install maven` o `sudo apt install maven`.
- Puerto **8080** libre (configurable con `PORT`).

---

## 3. Configuración obligatoria de JWT

El backend **no arranca** si `JWT_SECRET` no está definido. Esto es intencional: la clave ya no vive en el repositorio.

La clave debe tener **al menos 32 bytes**. Ejemplos para generarla:

### PowerShell
```powershell
$bytes = New-Object byte[] 48
[Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
```

### OpenSSL
```bash
export JWT_SECRET="$(openssl rand -base64 48)"
```

### Alternativa simple para desarrollo local
```powershell
$env:JWT_SECRET = "machan-store-clave-local-de-al-menos-32-bytes-2026"
```

> No usar la clave de ejemplo en producción ni subirla al repositorio.
> `src/main/resources/application-test.yml` contiene una clave **solo para pruebas automatizadas**; no se usa en desarrollo ni producción.

---

## 4. Ejecución

### 4.1 Desarrollo con H2 (por defecto)

```powershell
cd ProyectoFullstack2-Backend-main
$env:JWT_SECRET = "machan-store-clave-local-de-al-menos-32-bytes-2026"
mvn spring-boot:run
```

La API queda en `http://localhost:8080`.

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs
- Consola H2: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:file:./data/machan_store`
  - Usuario: `sa`
  - Contraseña: vacía

### 4.2 MySQL

```powershell
$env:JWT_SECRET = "machan-store-clave-local-de-al-menos-32-bytes-2026"
$env:SPRING_PROFILES_ACTIVE = "mysql"
$env:MYSQL_HOST = "localhost"
$env:MYSQL_PORT = "3306"
$env:MYSQL_DB = "machan_store"
$env:MYSQL_USER = "root"
$env:MYSQL_PASSWORD = "root"
mvn spring-boot:run
```

### 4.3 Variables de entorno

| Variable | Obligatoria | Por defecto | Descripción |
|---|---|---|---|
| `JWT_SECRET` | **Sí** | — | Clave HMAC-SHA256 (mínimo 32 bytes). |
| `PORT` | No | `8080` | Puerto HTTP. |
| `SPRING_PROFILES_ACTIVE` | No | `dev` | `dev` (H2) o `mysql`. |
| `ALLOWED_ORIGINS` | No | `http://localhost:5173,...` | Orígenes CORS separados por coma. |
| `MYSQL_HOST` | Solo perfil mysql | `localhost` | Host MySQL. |
| `MYSQL_PORT` | Solo perfil mysql | `3306` | Puerto MySQL. |
| `MYSQL_DB` | Solo perfil mysql | `machan_store` | Nombre de base. |
| `MYSQL_USER` | Solo perfil mysql | `root` | Usuario MySQL. |
| `MYSQL_PASSWORD` | Solo perfil mysql | `root` | Contraseña MySQL. |

---

## 5. Autenticación JWT

### 5.1 Flujo

1. `POST /api/v1/auth/login` valida credenciales con BCrypt.
2. Devuelve un **access token** (1 hora) y un **refresh token** (24 horas).
3. El frontend envía el access token en `Authorization: Bearer <token>`.
4. Cuando el access token expira, el frontend llama a `POST /api/v1/auth/refresh` con el refresh token.
5. El backend valida que sea `tipo = refresh`, emite un par nuevo y **rota** el refresh token.
6. Un access token **no** sirve en `/refresh`; un refresh token **no** autentica endpoints protegidos.

### 5.2 Claims del token

| Claim | Descripción |
|---|---|
| `sub` | Correo del usuario |
| `id` | Id del usuario |
| `nombre` | Nombre para el frontend |
| `rol` | `ADMIN`, `VENDEDOR` o `CLIENTE` |
| `tipo` | `access` o `refresh` |
| `jti` | Identificador único del token |
| `iat` / `exp` | Emisión y expiración |

### 5.3 Ejemplo de login

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@machanstore.cl","password":"admin123"}'
```

Respuesta:
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "expiresInMs": 3600000,
  "refreshExpiresInMs": 86400000,
  "usuario": {
    "id": 1,
    "nombre": "Administrador",
    "apellidos": "Machan Store",
    "run": "12345678-5",
    "email": "admin@machanstore.cl",
    "direccion": "Av. Providencia 1234, Santiago",
    "rol": "ADMIN"
  }
}
```

### 5.4 Renovar sesión

```bash
curl -X POST http://localhost:8080/api/v1/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{"refreshToken":"<refresh-token>"}'
```

---

## 6. Cuentas demo

Se crean automáticamente al iniciar si no existen:

| Rol | Correo | Contraseña | RUN |
|---|---|---|---|
| ADMIN | `admin@machanstore.cl` | `admin123` | `12345678-5` |
| VENDEDOR | `vendedor@machanstore.cl` | `vendedor123` | `13456789-9` |
| CLIENTE | `cliente@machanstore.cl` | `cliente123` | `15678901-1` |
| CLIENTE | `daniela@correo.cl` | `cliente123` | `16789012-1` |

---

## 7. Endpoints principales

### Autenticación — `/api/v1/auth`
| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| POST | `/registro` | Público | Registro con nombre, apellidos, RUN, correo, contraseña y dirección. |
| POST | `/login` | Público | Login; devuelve access + refresh token. |
| POST | `/refresh` | Público | Renueva la sesión con refresh token. |
| GET | `/me` | Autenticado | Datos del usuario de la sesión. |

### Productos
| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| GET | `/api/v1/productos` | Público | Catálogo básico. |
| GET | `/api/v1/productos/{id}` | Público | Detalle básico. |
| POST | `/api/v1/productos` | ADMIN | Crear producto. |
| PUT | `/api/v1/productos/{id}` | ADMIN | Actualización parcial (campos omitidos se conservan). |
| PATCH | `/api/v1/productos/{id}/stock` | ADMIN | Actualizar stock. |
| PUT | `/api/v1/productos/{id}/stock` | ADMIN | Actualizar stock (compatibilidad). |
| DELETE | `/api/v1/productos/{id}` | ADMIN | Eliminar (409 si ya fue vendido). |
| GET | `/api/v2/productos` | Público | Catálogo con categoría, `categoriaId` y estadísticas. |

### Categorías — `/api/v1/categorias`
| Método | Ruta | Acceso |
|---|---|---|
| GET | `/` | Público |
| GET | `/{id}` | Público |
| POST | `/` | ADMIN |
| PUT | `/{id}` | ADMIN |
| DELETE | `/{id}` | ADMIN |

### Boletas — `/api/v1/boletas`
| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| POST | `/` | Autenticado | Checkout con items, cupón, despacho y pago. |
| GET | `/` | Autenticado | ADMIN/VENDEDOR ven todas; CLIENTE solo las suyas. |
| GET | `/mis-boletas` | Autenticado | Órdenes propias. |
| GET | `/{id}` | Dueño o staff | Detalle. |
| PATCH | `/{id}/estado` | ADMIN | Cambiar estado. |

### Usuarios — `/api/v1/usuarios`
| Método | Ruta | Acceso |
|---|---|---|
| GET | `/` | ADMIN |
| GET | `/{id}` | ADMIN |
| POST | `/` | ADMIN |
| PUT | `/{id}` | ADMIN |
| PATCH | `/{id}/rol` | ADMIN |
| DELETE | `/{id}` | ADMIN |

---

## 8. Checkout, despacho y pago simulado

### Reglas de despacho
- Envío **gratis** desde **$50.000**.
- Bajo ese monto: **$4.990**.

### Métodos de pago
- `TRANSFERENCIA`: aprobado.
- `TARJETA`: requiere 16 dígitos.

### Tarjetas de prueba
| Número | Resultado |
|---|---|
| `1234567890123456` | Pago aprobado |
| `4000000000000002` | Pago rechazado |
| Cualquier tarjeta terminada en `0000` | Pago rechazado |

### Comportamiento
- Pago aprobado → boleta `PAGADA`, stock descontado.
- Pago rechazado → boleta `RECHAZADA`, **stock intacto**.
- Solo se guardan los últimos 4 dígitos de la tarjeta.
- Una boleta `RECHAZADA` no puede reactivarse a `PAGADA`.
- Al cancelar una boleta con stock descontado, el stock se repone.

### Cupones
| Cupón | Descuento |
|---|---|
| `DUOC20` o correo `@duocuc.cl` | 20% |
| `PRIDE10` | 10% |

---

## 9. Pruebas

```powershell
cd ProyectoFullstack2-Backend-main
$env:JWT_SECRET = "machan-store-clave-local-de-al-menos-32-bytes-2026"
mvn test
```

Resultado esperado: **42 pruebas, 0 fallos**.

La suite `ApiIntegrationTest` cubre:
- registro, login, refresh, claims JWT y 401;
- roles y accesos denegados (403);
- CRUD de productos, PUT parcial y stock;
- checkout aprobado y rechazado;
- descuento y reposición de stock;
- CORS, Swagger y errores JSON.

---

## 10. Estructura del proyecto

```text
src/main/java/cl/duoc/machan/
├── config/       # Seguridad, OpenAPI, CORS, datos iniciales
├── dto/          # Requests/Responses validados
├── exception/    # Manejo global de errores
├── model/        # Entidades JPA y enums
├── repository/   # Spring Data JPA
├── security/     # JWT y filtro de autenticación
├── service/      # Reglas de negocio y transacciones
├── util/         # Validación de RUN
└── web/          # Controladores REST
```

---

## 11. Documentación del proyecto

La documentación transversal está en la carpeta `docs/`:

- `ERS.md` — Especificación de Requerimientos de Software.
- `CHECKLIST-RETROALIMENTACION.md` — Correcciones de la EP3 y evidencia.
- `PLAN-WILLIAM.md` — Plan de trabajo y verificación.
- `GUIA-PRESENTACION.md` — Guion de defensa, JWT, modelo de datos y demo.
- `GUIA-COMMITS.md` — Cómo publicar el historial en GitHub.

---

## 12. Notas de seguridad

- No versionar `.env`, `data/` ni secretos.
- `JWT_SECRET` se configura por entorno.
- Las contraseñas se almacenan con BCrypt.
- El frontend nunca define precios ni stock: el backend es la fuente de verdad.
- En producción se recomienda HTTPS, cookies `HttpOnly` para refresh tokens y revocación por dispositivo.
