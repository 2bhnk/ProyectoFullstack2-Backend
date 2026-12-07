# Guía de commits y publicación en GitHub

**Problema detectado en la EP3:** solo 7 commits, todos el mismo día, sin evidencia de trabajo distribuido.

**Objetivo:** publicar el proyecto con un historial claro, temático y distribuido entre Benjamín y William.

> **Regla importante:** no se deben falsificar fechas ni autoría. Cada integrante debe commitear desde su propia cuenta, después de revisar y probar lo que sube. La distribución de commits debe reflejar responsabilidades reales de verificación, pruebas y documentación.

> **Kevin Pérez Droguett no participa en esta entrega.** No asignarle commits ni tareas.

---

## 1. Situación actual

Los repositorios ya tienen un historial publicado y las carpetas locales están sincronizadas con `main`:

- Backend: `https://github.com/2bhnk/ProyectoFullstack2-Backend` (6 commits temáticos publicados).
- Frontend: `https://github.com/2bhnk/ProyectoFullstack2-Frontend` (7 commits temáticos publicados).

Método recomendado para cambios futuros: trabajar directamente en la carpeta local (ya tiene `.git`), crear commits temáticos y ejecutar `git pull origin main --rebase` antes de `git push`. No se debe simular ni reescribir el historial.

---

## 2. Preparación (una vez)

### 2.1 Configurar identidad
Cada integrante configura su nombre y correo de GitHub:

```powershell
git config --global user.name "Nombre Apellido"
git config --global user.email "correo@github.com"
```

### 2.2 Verificar `.gitignore`

**Backend** debe ignorar:
```gitignore
target/
data/
*.log
.idea/
*.iml
.vscode/
.env
```

**Frontend** debe ignorar:
```gitignore
node_modules/
dist/
.vite/
.vscode/
coverage/
.env
```

Nunca subir:
- `data/` (base H2 local),
- `target/` (compilados),
- `node_modules/`,
- `dist/`,
- `coverage/`,
- archivos `.env` con secretos,
- el valor real de `JWT_SECRET`.

---

## 3. Backend: secuencia de commits sugerida

### 3.1 Clonar el remoto y copiar archivos

```powershell
cd C:\Users\tapia\Desktop
git clone https://github.com/2bhnk/ProyectoFullstack2-Backend.git repo-backend
```

Copiar desde `fullstack2\ProyectoFullstack2-Backend-main` hacia `repo-backend`:
- `src/`
- `pom.xml`
- `README.md`
- `.gitignore`
- `docs/` (copiar la carpeta `fullstack2\docs` completa)

No copiar `target/`, `data/`, `.idea/` ni `.env`.

Verificar:
```powershell
cd repo-backend
git status
```

### 3.2 Commits (uno por bloque)

```powershell
# 1. Seguridad JWT
git add src/main/java/cl/duoc/machan/security src/main/java/cl/duoc/machan/service/AuthService.java `
        src/main/java/cl/duoc/machan/web/AuthController.java `
        src/main/java/cl/duoc/machan/dto/AuthResponse.java `
        src/main/java/cl/duoc/machan/dto/RefreshTokenRequest.java `
        src/main/java/cl/duoc/machan/config/SecurityConfig.java `
        src/main/resources/application.yml src/main/resources/application-test.yml
git commit -m "feat(auth): implementar refresh token y exigir JWT_SECRET"

# 2. Datos personales del usuario
git add src/main/java/cl/duoc/machan/model/Usuario.java `
        src/main/java/cl/duoc/machan/dto/RegistroRequest.java `
        src/main/java/cl/duoc/machan/dto/UsuarioResponse.java `
        src/main/java/cl/duoc/machan/dto/UsuarioAdminRequest.java `
        src/main/java/cl/duoc/machan/service/UsuarioService.java `
        src/main/java/cl/duoc/machan/util/RunValidator.java `
        src/main/java/cl/duoc/machan/repository/UsuarioRepository.java `
        src/main/java/cl/duoc/machan/config/DataSeeder.java
git commit -m "feat(usuarios): agregar RUN, apellidos y direccion con validacion"

# 3. Checkout, despacho y pago simulado
git add src/main/java/cl/duoc/machan/model/Boleta.java `
        src/main/java/cl/duoc/machan/model/EstadoBoleta.java `
        src/main/java/cl/duoc/machan/model/EstadoPago.java `
        src/main/java/cl/duoc/machan/model/MetodoPago.java `
        src/main/java/cl/duoc/machan/dto/CrearBoletaRequest.java `
        src/main/java/cl/duoc/machan/dto/BoletaResponse.java `
        src/main/java/cl/duoc/machan/service/BoletaService.java `
        src/main/java/cl/duoc/machan/service/PagoSimuladoService.java `
        src/main/java/cl/duoc/machan/web/BoletaController.java
git commit -m "feat(boletas): agregar despacho, pago simulado y estado rechazado"

# 4. PUT parcial seguro
git add src/main/java/cl/duoc/machan/service/ProductoService.java `
        src/main/java/cl/duoc/machan/dto/ProductoV2Response.java
git commit -m "fix(productos): conservar campos omitidos en actualizaciones parciales"

# 5. Pruebas de integración
git add src/test/java/cl/duoc/machan/ApiIntegrationTest.java
git commit -m "test(backend): cubrir refresh, pagos rechazados y PUT parcial"

# 6. Documentación
git add docs README.md
git commit -m "docs: agregar ERS, checklist, plan de trabajo y guia de presentacion"

# 7. Limpieza final
git add .gitignore
git commit -m "chore: actualizar reglas de ignorados del backend"
```

### 3.3 Publicar

```powershell
git branch -M main
git pull origin main --rebase
git push origin main
```

Si el remoto tiene historias no relacionadas:
```powershell
git pull origin main --allow-unrelated-histories
# resolver conflictos, luego:
git commit
git push origin main
```

No usar `git push --force` sobre `main` sin respaldo.

---

## 4. Frontend: secuencia de commits sugerida

### 4.1 Clonar y copiar

```powershell
cd C:\Users\tapia\Desktop
git clone https://github.com/2bhnk/ProyectoFullstack2-Frontend.git repo-frontend
```

Copiar desde `fullstack2\ProyectoFullstack2-Frontend-main`:
- `src/`
- `package.json`
- `package-lock.json`
- `vite.config.js`
- `index.html`
- `README.md`
- `.gitignore`

No copiar `node_modules/`, `dist/`, `coverage/`.

### 4.2 Commits

```powershell
# 1. Refresh token y sesión
git add src/services/api.js src/context/AuthContext.jsx
git commit -m "feat(auth): guardar refresh token y renovar sesion automaticamente"

# 2. Registro con datos completos
git add src/pages/Registro.jsx src/pages/Registro.test.jsx
git commit -m "feat(registro): agregar RUN, apellidos y direccion con validaciones"

# 3. Checkout con despacho y pago
git add src/pages/Checkout.jsx src/pages/Checkout.test.jsx `
        src/pages/Carrito.jsx src/pages/Carrito.test.jsx src/App.jsx
git commit -m "feat(checkout): agregar despacho, pago aprobado y pago rechazado"

# 4. CRUD de productos y semántica del panel
git add src/pages/Admin.jsx src/pages/Admin.test.jsx `
        src/context/CartContext.jsx src/context/CartContext.test.jsx
git commit -m "feat(admin): agregar CRUD de productos y etiquetas semanticas"

# 5. Órdenes con despacho y estado de pago
git add src/pages/Pedidos.jsx
git commit -m "feat(pedidos): mostrar despacho y estado del pago en el detalle"

# 6. Pruebas y cobertura
git add src/components/Navbar.test.jsx src/components/ProductCard.test.jsx `
        src/context/AuthContext.test.jsx vite.config.js
git commit -m "test(frontend): ampliar suite a 54 pruebas y cobertura sobre 80%"

# 7. Documentación
git add README.md
git commit -m "docs: actualizar README con ejecucion, cuentas demo y pruebas"
```

### 4.3 Publicar

```powershell
git branch -M main
git pull origin main --rebase
git push origin main
```

---

## 5. Distribución sugerida entre integrantes

| Repositorio | Commit | Responsable sugerido |
|---|---|---|
| Backend | `feat(auth): refresh token y JWT_SECRET` | Benjamín |
| Backend | `feat(usuarios): RUN, apellidos y direccion` | Benjamín |
| Backend | `feat(boletas): despacho y pago rechazado` | Benjamín |
| Backend | `fix(productos): PUT parcial` | Benjamín |
| Backend | `test(backend): integracion` | William (revisa y ejecuta) |
| Backend | `docs: ERS y guias` | William (ordena y publica) |
| Frontend | `feat(auth): refresh token` | Benjamín |
| Frontend | `feat(registro): datos completos` | Benjamín |
| Frontend | `feat(checkout): despacho y pago` | Benjamín |
| Frontend | `feat(admin): CRUD productos` | William (revisa y prueba) |
| Frontend | `feat(pedidos): detalle de pago` | William |
| Frontend | `test(frontend): cobertura` | William |
| Frontend | `docs: README` | William |

**Criterio de trabajo distribuido:** William debe ejecutar las pruebas, revisar los archivos que commitea y poder explicar su contenido. No se trata de cambiar el autor de un commit, sino de que cada uno sea responsable de lo que publica.

---

## 6. Verificación final en GitHub

- [ ] Cada repositorio tiene al menos 6 commits temáticos.
- [ ] Los commits aparecen con autores Benjamín y William.
- [ ] No hay `node_modules/`, `target/`, `data/`, `dist/` ni `coverage/` versionados.
- [ ] No hay secretos reales en el historial (`JWT_SECRET`, contraseñas, `.env`).
- [ ] El README se renderiza y explica cómo ejecutar el proyecto.
- [ ] `docs/` está disponible en el repositorio backend.
- [ ] El frontend enlaza la documentación.
- [ ] La rama por defecto es `main`.
- [ ] El proyecto clonado desde cero arranca siguiendo el README.

---

## 7. Comandos útiles

```powershell
# Ver estado y diferencias
git status
git diff

# Ver historial resumido
git log --oneline --graph --decorate --all

# Ver autores
git shortlog -sne

# Ver archivos versionados (buscar basura)
git ls-files | Select-String -Pattern "node_modules|target/|dist/|coverage/|data/"

# Deshacer un add (sin perder cambios)
git restore --staged archivo.txt

# Quitar un archivo ya versionado por error
git rm --cached archivo.txt
git commit -m "chore: dejar de versionar archivo generado"
```

---

## 8. Si el remoto ya tiene los archivos viejos

Si al clonar ya existen los archivos y solo hay cambios locales:

1. Copiar los archivos nuevos sobre el clon.
2. Revisar `git status`.
3. Hacer los commits por bloque.
4. `git pull origin main --rebase` antes de push.
5. Resolver conflictos conservando la versión corregida.
6. Nunca usar `git push --force` sin haber respaldado la rama.

---

## 9. Mensajes de commit recomendados (formato)

```text
tipo(alcance): descripción breve en imperativo

Cuerpo opcional: qué cambia y por qué.
```

Tipos usados: `feat`, `fix`, `test`, `docs`, `chore`, `refactor`.

Ejemplos correctos:
- `feat(checkout): agregar despacho y pago rechazado`
- `fix(productos): conservar campos en PUT parcial`
- `test(auth): cubrir refresh token y claims JWT`
- `docs: agregar ERS y checklist de retroalimentacion`

Evitar:
- `cambios`
- `arreglos varios`
- `commit final`
- `ahora sí`
