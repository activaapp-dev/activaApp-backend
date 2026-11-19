# Data Model: Recordatorios y Notificaciones

Delta sobre `../000-producto/data-model.md`.

## `recordatorios`

| Campo | Tipo | Regla |
|-------|------|-------|
| id | BIGINT PK | auto |
| habito_id | BIGINT FK | hábito del usuario |
| usuario_id | BIGINT FK | dueño |
| mensaje | VARCHAR(140) | obligatorio |
| hora | TIME | `HH:MM` |
| dias_semana | VARCHAR(20) | ISO 1–7, no vacío |
| activo | BOOLEAN | toggle sin eliminar |
| created_at / updated_at | TIMESTAMP | auditoría |

Al eliminar el hábito (soft delete), los recordatorios se marcan inactivos.

## `preferencias_notificacion`

`usuario_id` único, `notificaciones_activas` (global), `limite_diario` 1–5 default 5,
`updated_at`. Se crea con defaults al primer acceso.

## `notificaciones_enviadas`

| Campo | Tipo | Regla |
|-------|------|-------|
| id | BIGINT PK | auto |
| usuario_id | BIGINT FK | destinatario |
| recordatorio_id | BIGINT FK | SET NULL |
| tipo | VARCHAR(30) | `RECORDATORIO`, `RACHA_RIESGO`, `MOTIVACIONAL` |
| estado | VARCHAR(20) | `ENVIADA`, `OMITIDA`, `ERROR` |
| motivo | VARCHAR(40) | `LIMITE`, `SIN_PERMISO`, `GLOBAL_OFF`, `HABITO_OFF`, `SIN_SUSCRIPCION`, `ERROR_PUSH` |
| enviada_en | TIMESTAMP | fecha/hora Bogotá |
| detalle | VARCHAR(255) | sin PII |

Índice `(usuario_id, enviada_en)`. El límite cuenta solo `estado='ENVIADA'` del día.

## `push_subscriptions`

`usuario_id`, `endpoint` único, `p256dh`, `auth`, `activa`, `created_at`, `updated_at`.
Varias por usuario; 404/410 → `activa=false`.

## Invariantes

1. Un recordatorio solo existe para un hábito del mismo usuario.
2. El envío nunca supera `limite_diario` notificaciones `ENVIADA` por fecha Bogotá.
3. Global off impide cualquier envío, aunque el recordatorio esté activo.
4. Los intentos omitidos se registran; no consumen el límite.
5. Nunca se guardan claves push en logs ni en la bitácora.
