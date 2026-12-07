# Plan de trabajo — William Zamorano

**Proyecto:** MachanStore — Fullstack 2  
**Responsable de este plan:** William Zamorano  
**Coordinación:** Benjamín Tapia  
**Excluido:** Kevin Pérez Droguett (no participa en esta entrega; no asignarle tareas).

> Contexto: Benjamín ya implementó las correcciones de código de la EP3 (checkout, JWT/refresh, CRUD de productos, datos de usuario, PUT parcial, pruebas y documentación). Las tareas de William son **verificar, publicar, presentar y respaldar** el trabajo, más las mejoras que alcance a agregar. Cada tarea tiene un criterio de aceptación para que no quede ambigua.

---

## Prioridad 0 — Bloqueantes para entregar

### T1. Verificar el entorno completo en tu equipo
**Tiempo estimado:** 2 horas  
**Depende de:** Benjamín (código ya está en la carpeta compartida).

Pasos:
1. Copiar/actualizar las carpetas `ProyectoFullstack2-Backend-main` y `ProyectoFullstack2-Frontend-main`.
2. Verificar Java 17+ y Maven (`java -version`, `mvn -version`).
3. Generar una clave JWT propia y arrancar el backend:
   ```powershell
   cd ProyectoFullstack2-Backend-main
   $env:JWT_SECRET = "machan-store-clave-local-de-al-menos-32-bytes-2026"
   mvn spring-boot:run
   ```
4. En otra terminal, arrancar el frontend:
   ```powershell
   cd ProyectoFullstack2-Frontend-main
   npm install
   npm run dev
   ```
5. Abrir `http://localhost:5173` y `http://localhost:8080/swagger-ui.html`.

**Criterio de aceptación:** ambos servidores arrancan sin errores y el catálogo carga productos desde el backend.

**Evidencia a enviar:** captura de las dos terminales y de la home con productos.

---

### T2. Ejecutar la batería de pruebas y guardar resultados
**Tiempo estimado:** 45 minutos.

```powershell
# Backend
cd ProyectoFullstack2-Backend-main
$env:JWT_SECRET = "machan-store-clave-local-de-al-menos-32-bytes-2026"
mvn test

# Frontend
cd ..\ProyectoFullstack2-Frontend-main
npm test
npm run coverage
```

**Criterio de aceptación:**
- Backend: `BUILD SUCCESS`, 42 pruebas, 0 fallos.
- Frontend: 54 pruebas aprobadas.
- Cobertura: statements ≥ 80%, lines ≥ 80%, functions ≥ 80%, branches ≥ 70%.

**Evidencia a enviar:** captura del resumen de Maven y de la tabla de cobertura.

---

### T3. Revisar y complementar los commits publicados
**Tiempo estimado:** 45 minutos.  
**Depende de:** T1.

> Benjamín ya publicó **6 commits temáticos en el backend** y **7 en el frontend** sobre `main`. La retroalimentación pedía trabajo distribuido; por eso William debe revisar esos commits y agregar al menos uno propio desde su cuenta (por ejemplo, evidencias, ajustes de README o una mejora verificada).

Pasos:
1. Ejecutar `git pull origin main` en ambas carpetas locales.
2. Revisar `git log --oneline --graph` y entender cada commit.
3. Verificar que `.gitignore` excluya `node_modules/`, `dist/`, `target/`, `data/`, `coverage/` y `.env`.
4. Agregar un commit propio con una mejora real (evidencia, README o corrección menor) y subirlo.
5. Verificar en GitHub que los commits y los README se vean correctamente.

**Criterio de aceptación:** historial temático visible en ambos repositorios, al menos un commit propio de William y sin archivos generados versionados.

**Evidencia a enviar:** enlaces a los commits y captura de la pestaña "Commits".

---

## Prioridad 1 — Presentación y defensa

### T4. Preparar la sección de modelo de datos
**Tiempo estimado:** 1 hora.

Estudiar y exponer:
- Entidades `Usuario`, `Producto`, `Categoria`, `Boleta`, `DetalleBoleta`.
- Relaciones: usuario 1→N boletas; boleta 1→N detalles; producto 1→N detalles; categoría 1→N productos.
- Campos nuevos: `run`, `apellidos`, `direccion` en Usuario; despacho, pago y `stockDescontado` en Boleta.
- Por qué `DetalleBoleta` guarda el precio unitario histórico.
- Por qué una boleta rechazada no descuenta stock.

**Criterio de aceptación:** explicar el diagrama ER sin leer, en menos de 3 minutos, y responder:
- ¿Por qué `stockDescontado`?
- ¿Qué pasa si se elimina un producto vendido?
- ¿Por qué el total se calcula en el backend?

**Evidencia:** ensayo cronometrado con Benjamín.

---

### T5. Preparar la demo de administración
**Tiempo estimado:** 1 hora.

Guion:
1. Login como `admin@machanstore.cl` / `admin123`.
2. Ir a **Admin → Productos (CRUD)**.
3. Crear una figura de prueba.
4. Editarla dejando campos vacíos para demostrar que el PUT parcial no borra datos.
5. Eliminarla.
6. Ir a **Inventario** y cambiar el stock.
7. Ir a **Usuarios** y mostrar RUN, apellidos y dirección.

**Criterio de aceptación:** la demo corre sin errores y en menos de 4 minutos.

---

### T6. Preparar la demo de cliente y checkout
**Tiempo estimado:** 1 hora.

Guion:
1. Registrar un cliente nuevo con RUN válido (ej: `18000001-1`) y dirección.
2. Agregar dos figuras al carrito.
3. Aplicar cupón `DUOC20`.
4. Ir a checkout, ingresar dirección y comuna.
5. Pagar con `1234567890123456` → boleta aprobada.
6. Repetir con `4000000000000002` → boleta rechazada y stock intacto.
7. Ir a **Mis Pedidos** y mostrar el detalle con despacho y estado del pago.

**Criterio de aceptación:** explicar la diferencia entre pago aprobado y rechazado, y mostrar que el stock cambia solo en el aprobado.

---

### T7. Ensayo general y preguntas del profesor
**Tiempo estimado:** 1,5 horas.

Revisar `docs/GUIA-PRESENTACION.md` y practicar:
- Explicación de JWT (header, payload, firma, claims, expiración).
- Diferencia access token vs refresh token.
- Flujo de refresh y rotación.
- Por qué el secreto va en variable de entorno.
- Integración frontend-backend (`fetch`, CORS, `AuthContext`, `CartContext`, rutas protegidas).
- Por qué un `401` no es lo mismo que un `403`.

**Criterio de aceptación:** responder las 10 preguntas de la guía sin dudar más de 5 segundos.

---

## Prioridad 2 — Calidad y respaldo

### T8. Revisar Swagger y CORS en entorno limpio
**Tiempo estimado:** 45 minutos.

- Abrir `/swagger-ui.html`.
- Probar `login`, `refresh`, `GET /api/v1/productos` y `POST /api/v1/boletas` con Bearer.
- Verificar que el frontend en `http://localhost:5173` no tenga errores CORS.
- Revisar la consola del navegador y la pestaña Network.

**Criterio de aceptación:** no hay errores CORS ni respuestas 500 inesperadas.

---

### T9. Grabar video de respaldo de la demo
**Tiempo estimado:** 45 minutos.

- Grabar pantalla completa con audio.
- Mostrar: login admin, CRUD producto, registro cliente, carrito, checkout aprobado, checkout rechazado y órdenes.
- Guardar en `docs/evidencia/demo-respaldo.mp4` o subir a Drive/YouTube no listado.

**Criterio de aceptación:** video de 5–8 minutos, reproducible, con las dos compuertas de pago.

---

### T10. Completar evidencias en la carpeta `docs/`
**Tiempo estimado:** 30 minutos.

Agregar:
- `docs/evidencia/pruebas-backend.png`
- `docs/evidencia/pruebas-frontend.png`
- `docs/evidencia/cobertura.png`
- `docs/evidencia/swagger.png`
- `docs/evidencia/demo-aprobada.png`
- `docs/evidencia/demo-rechazada.png`

**Criterio de aceptación:** todas las imágenes existen y son legibles.

---

## Mejoras opcionales (solo si sobra tiempo)

| Tarea | Valor | Tiempo |
|---|---|---|
| Agregar colección Postman de la API | Alto para demostrar pruebas manuales | 1 h |
| Agregar badge de cobertura al README | Presentación | 20 min |
| Agregar prueba E2E con Playwright del checkout | Alto, pero puede ser riesgoso | 3 h |
| Capturas de pantalla en los README | Mejora la primera impresión | 30 min |
| Revisar textos y ortografía de la UI | Pulido | 30 min |

No iniciar una mejora opcional si alguna tarea de Prioridad 0 o 1 está pendiente.

---

## Distribución sugerida de commits (resumen)

| Commit | Autor sugerido | Contenido |
|---|---|---|
| `feat(auth): agregar refresh token y exigir JWT_SECRET` | Benjamín | Backend seguridad |
| `feat(usuario): agregar RUN, apellidos y direccion` | Benjamín | Modelo + registro |
| `feat(boletas): checkout con despacho y pago rechazado` | Benjamín | Backend boletas |
| `feat(frontend): checkout y datos de registro` | Benjamín | Checkout + Registro |
| `feat(frontend): CRUD de productos en panel admin` | William | Admin + pruebas |
| `test(frontend): ampliar cobertura a 80%` | William | Pruebas |
| `docs: agregar ERS, checklist y guía de presentación` | Benjamín | Documentación |
| `docs: actualizar READMEs y guía de ejecución` | William | READMEs |
| `fix(productos): conservar campos en PUT parcial` | Benjamín | Bugfix |
| `chore: ignorar data, target y node_modules` | William | Limpieza |

La secuencia completa con comandos está en `docs/GUIA-COMMITS.md`.

---

## Definición de "terminado" para William

- [ ] T1 Entorno verificado.
- [ ] T2 Pruebas y cobertura ejecutadas con evidencia.
- [ ] T3 Commits publicados en GitHub.
- [ ] T4 Modelo de datos explicado.
- [ ] T5 Demo admin ensayada.
- [ ] T6 Demo cliente/checkout ensayada.
- [ ] T7 Ensayo general y preguntas.
- [ ] T8 Swagger/CORS revisados.
- [ ] T9 Video de respaldo grabado.
- [ ] T10 Evidencias en `docs/evidencia/`.

**Regla de coordinación:** cualquier bloqueo se avisa a Benjamín el mismo día. No se deja una tarea para el día de la presentación.
