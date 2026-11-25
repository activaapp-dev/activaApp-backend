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
| dias_semana | VARCHAR(20) | ISO 1–7, no vacío; diaria = `1,2,3,4,5,6,7` |
| activo | BOOLEAN | toggle sin eliminar; default `true` |
| created_at / updated_at | TIMESTAMP | auditoría |

El `activo` es por recordatorio. Se permiten varios recordatorios por hábito (CP11.8) y cada
uno conserva su propio estado; el toggle del hábito es un estado adicional e independiente
(A-1/A-12).

Al eliminar el hábito (soft delete), los recordatorios se marcan inactivos y se conserva el
historial (CP11.13/CP6.3). HU-11 CA6 se implementa como desactivación, no borrado físico.

## `preferencias_notificacion`

`usuario_id` único, `notificaciones_activas` (global, default `true`), `limite_diario` **1–10**
default **5**, `updated_at`. Se crea con defaults al primer acceso (A-7).

## `preferencias_habito_notificacion`

Cambio **V3 planificado**; no crear la migración en esta entrega documental.

| Campo | Tipo | Regla |
|-------|------|-------|
| habito_id | BIGINT PK/FK | hábito del usuario |
| usuario_id | BIGINT FK | dueño |
| activa | BOOLEAN | default `true`; no modifica `recordatorios.activo` |
| updated_at | TIMESTAMP | auditoría |

Si no existe fila, el hábito se considera activo. Apagar el hábito detiene todos sus envíos
sin borrar recordatorios ni sobrescribir sus estados individuales (A-12/A-13).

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

1. Un recordatorio solo existe para un hábito del mismo usuario; se permiten varios por
   hábito.
2. El envío efectivo requiere global activo AND hábito activo AND recordatorio activo.
3. El envío nunca supera `limite_diario` notificaciones `ENVIADA` por fecha Bogotá; no hay
   tope de recordatorios activos (A-3).
4. Con más recordatorios que cupo, el orden es `hora` ascendente y desempate por ID
   ascendente; los omitidos no se reprograman el mismo día (A-10).
5. Los intentos omitidos se registran; no consumen el límite.
6. Nunca se guardan claves push en logs ni en la bitácora.
