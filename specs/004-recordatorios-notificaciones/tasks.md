# Tasks: Recordatorios y Notificaciones

**Input**: `specs/004-recordatorios-notificaciones/spec.md` · **Prereqs**: 002 (hábitos)

## Phase 1 — Tests

- [x] T401 [P] [US1] Validación de mensaje, hora `HH:MM` y días; diaria = `1,2,3,4,5,6,7`; hábito propio
- [x] T402 [P] [US2] Dos niveles: global off prevalece; toggle por hábito y por recordatorio persisten de forma independiente
- [x] T403 [P] [US3] Límite 1–10/default 5 (D2, A-7), rechazo fuera de rango y reinicio a medianoche Bogotá
- [x] T404 [P] [US4] Envío con mensaje configurado y nombre de hábito; omisiones por límite, permiso, hábito y suscripción; orden hora/ID sin reprogramación
- [x] T405 [P] [US4] Rotación de suscripciones y desactivación ante 404/410

## Phase 2 — Implementación

- [x] T406 [P] Entidades `Recordatorio`, `PreferenciaNotificacion`,
      `PreferenciaHabitoNotificacion`, `NotificacionEnviada`, `PushSubscription` +
      repositorios
- [x] T407 [US1] `RecordatorioService` CRUD con mensaje/hora/días
- [x] T408 [US2] Preferencias global, por hábito y por recordatorio; `PATCH` de estado en ambos niveles
- [x] T409 [US3] `PuedeEnviarService` con conteo diario Bogotá y límite 1–10
- [x] T410 [US4] `PushService` VAPID, envío, 404/410 y bitácora estado/motivo
- [x] T411 [US4] Scheduler por minuto y endpoint de suscripciones
- [x] T412 [US1-4] `RecordatorioController` y endpoint de historial
- [x] T413 [US1-4] Página Recordatorios: permiso, formulario, toggles en dos niveles y límite
- [x] T414 [US4] Service worker `frontend/public/sw.js` y registro de suscripción
- [x] T415 [US2] Migración V5: tabla `preferencias_habito_notificacion`
- [x] T416 [US2] Endpoint `PATCH /recordatorios/habitos/{habito_id}/estado`
- [x] T417 [US4] Orden determinista `hora`/ID y registro de omisiones sin reprogramación

## Dependencies

T406 → T407 → T408 → T409 → T410 → T411 → T412 → T413. T415 → T408/T416. T414 y T417
en paralelo tras T411.

## Decisiones cerradas

- **A-3**: sin tope de activos; se limita el envío y se registra `LIMITE`.
- **A-7**: rango 1–10, default 5; RF16 “máximo 5” se interpreta como default.
- **A-9**: `America/Bogota` fija, 00:00, sin DST.
- **A-10**: hora ascendente y desempate por ID; omitidos sin reprogramación.
- **A-12**: dos niveles independientes; envío efectivo = global AND hábito AND recordatorio.
- **A-5/A-15**: catálogo mínimo; sin confirmaciones para toggles ni límite.
- **Eliminación**: soft delete del hábito; recordatorios inactivos; historial conservado.

## Checkpoint

Recordatorio configurado dispara una push y respeta límite, permisos y toggles; cada omisión
queda registrada con motivo.
