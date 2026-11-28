# Tasks: Integración del MVP

**Input**: `specs/009-integracion-mvp/spec.md` · **Prereqs**: F1 (fundacional)

## Phase 1 — Tests (escribir primero)

- [ ] T201 [P] [US1] Registro: correo normalizado, duplicado case-insensitive, doble envío
- [ ] T202 [P] [US1] Registro: contraseña 2/4 rechaza, 3/4 acepta, confirmación distinta
- [ ] T203 [P] [US1] Login: mensaje genérico, campos vacíos, correo inválido, 5 fallos/15 min
- [ ] T204 [P] [US1] Refresh: rotación, revocación y reutilización rechazada
- [ ] T205 [P] [US3] Reset: token vigente, expirado, reutilizado y correo inexistente
- [ ] T206 [P] [US1-3] Mensajes exactos de CU01–CU03/HU-01–HU-03

- [ ] T207 [US2] CRUD de hábitos con soft delete y programación append-only
- [ ] T208 [US2] Validación de nombre único por cuenta (sobre hábitos no eliminados)
- [ ] T209 [US2] Marcar/desmarcar cumplimiento diario; un registro por hábito+fecha
- [ ] T210 [US2] Historial y conteo de días sin registro; días sin registro = no cumplido
- [ ] T211 [US2] Edición de hábito conserva historial y programación intactos
- [ ] T212 [US2] Eliminación con confirmación; éxito "Hábito eliminado correctamente."; registros históricos intactos

- [ ] T213 [US3] Configurar recordatorio: mensaje, hora HH:MM y días de la semana por hábito
- [ ] T214 [US3] Permiso del navegador obligatorio; sin permiso se solicita antes de guardar
- [ ] T215 [US3] Activar/desactivar global y por hábito; apagado global prevalece
- [ ] T216 [US3] Límite diario configurable 1–10, default 5; reinicio a medianoche America/Bogota
- [ ] T217 [US3] Push web incluye nombre del hábito; solo con permiso; si bloqueado, registrar OMITIDA/SIN_PERMISO
- [ ] T218 [US3] Omisiones registradas con motivo y no consumen el límite diario

- [ ] T219 [US4] Listado de contenidos en tarjetas con título, resumen, categoría y fuente
- [ ] T220 [US4] Filtro por categoría; búsqueda por palabra clave; sin coincidencias mensaje informativo
- [ ] T221 [US4] Paginación y orden por fecha de creación descendente; page/size respetados
- [ ] T222 [US4] Tarjeta >150 palabras → botón "Leer más"; detalle con texto completo y fuente
- [ ] T223 [US4] Contenido inactivo/oculto por identificador → 404; no visible ni accesible
- [ ] T224 [US4] Panel principal → contenido motivacional del día con fallback local

## Phase 2 — Implementación

- [ ] T225 [US1] Entidades `Usuario`, `RefreshToken`, `PasswordResetToken` + repositorios
- [ ] T226 [US1] DTOs de registro/login/refresh/reset con validaciones BCrypt y trim
- [ ] T227 [US1] `AuthService.registrar()` transaccional, BCrypt y auto-login
- [ ] T228 [US2] `AuthService.login()` con bloqueo y reset del contador de fallos
- [ ] T229 [US2] `AuthService.refresh()` rotativo y `logout()` revoca token presentado
- [ ] T230 [US3] `PasswordResetService` con token hasheado de 30 min y SMTP (en dev registra en log)
- [ ] T231 [US1-3] `AuthController` y `UsuarioController` (`/usuarios/me`)

- [ ] T232 [US2] Servicio `Habito` con validación de nombre único sobre hábitos no eliminados
- [ ] T233 [US2] `HabitoProgramaciones` append-only: cierra vigente (`vigente_hasta = hoy - 1`) e inserta nueva
- [ ] T234 [US2] `RegistroHabito` upsert por hábito+fecha; desmarcar actualiza `cumplido=false` sin borrar
- [ ] T235 [US2] Cálculos usan programación vigente, no recálculo retroactivo del pasado

- [ ] T236 [US3] Servicio `Recordatorio` con validación de permiso navegador antes de guardar
- [ ] T237 [US3] Scheduler de un minuto para envío de push Web con VAPID
- [ ] T238 [US3] Límite diario 1–10 en America/Bogota; omisiones registradas con motivo
- [ ] T239 [US3] Bitácora `notificaciones_enviadas` con estado y motivo de omisión
- [ ] T240 [US3] Web Push real con VAPID, service worker y caducidad de suscripción

- [ ] T241 [US4] `Microcontenido` en MongoDB con índices por categoría, estado y fecha
- [ ] T242 [US4] Endpoints de contenido de solo lectura con paginación, búsqueda y orden
- [ ] T243 [US4] Favoritos idempotentes por (usuario, contenido); tabla dedicada con PK compuesta

## Dependencies

T225 → T226 → T227 → T228 → T229 → T231 → T232 → T233 → T234 → T235.
T230 → T236 → T237 → T238 → T239 → T240 (en paralelo con T232→T233→T234→T235).
T241 → T242 → T243.
T215 tras T213. T218 tras T216. T223 tras T219. T224 tras T221.

## Checkpoint

Registro, login, refresh, bloqueo y recuperación funcionando con mensajes exactos; tests verdes.
CRUD de hábitos con soft delete, historial conservado y programación append-only.
Recordatorios con límite diario 1–10, push con permiso, omisiones sin consumir límite.
Contenidos con filtros/búsqueda/paginación, contenido inactivo 404, motivacional con fallback.
Ningún log contiene contraseñas, tokens, claves push ni datos personales.