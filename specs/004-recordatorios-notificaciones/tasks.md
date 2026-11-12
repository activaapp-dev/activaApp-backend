# Tasks: Recordatorios y Notificaciones

**Input**: `specs/004-recordatorios-notificaciones/spec.md` · **Prereqs**: 002 (hábitos)

## Phase 1 — Tests

- [ ] T401 [P] [US1] Validación de mensaje, hora `HH:MM` y días; hábito propio
- [ ] T402 [P] [US2] Preferencia global off prevalece; toggle por hábito persiste
- [ ] T403 [P] [US3] Límite 1–5/default 5, rechazo fuera de rango y reinicio a medianoche
- [ ] T404 [P] [US4] Envío con nombre de hábito; omisiones por límite, permiso y suscripción
- [ ] T405 [P] [US4] Rotación de suscripciones y desactivación ante 404/410

## Phase 2 — Implementación

- [ ] T406 [P] Entidades `Recordatorio`, `PreferenciaNotificacion`, `NotificacionEnviada`,
      `PushSubscription` + repositorios
- [ ] T407 [US1] `RecordatorioService` CRUD con mensaje/hora/días
- [ ] T408 [US2] Preferencias global y por hábito; `PATCH` de estado
- [ ] T409 [US3] `PuedeEnviarService` con conteo diario Bogotá y límite 1–5
- [ ] T410 [US4] `PushService` VAPID, envío, 404/410 y bitácora estado/motivo
- [ ] T411 [US4] Scheduler por minuto y endpoint de suscripciones
- [ ] T412 [US1-4] `RecordatorioController` y endpoint de historial
- [ ] T413 [US1-4] Página Recordatorios: permiso, formulario, toggles y límite
- [ ] T414 [US4] Service worker `frontend/public/sw.js` y registro de suscripción

## Dependencies

T406 → T407 → T408 → T409 → T410 → T411 → T412 → T413. T414 en paralelo tras T411.

## Checkpoint

Recordatorio configurado dispara una push y respeta límite, permisos y toggles; cada omisión
queda registrada con motivo.
