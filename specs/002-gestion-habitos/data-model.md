# Data Model: Gestión de Hábitos

Delta sobre `../000-producto/data-model.md`.

## `habitos`

| Campo | Tipo | Regla |
|-------|------|-------|
| id | BIGINT PK | auto |
| usuario_id | BIGINT FK | dueño |
| nombre | VARCHAR(120) | obligatorio, `trim` |
| nombre_normalizado | VARCHAR(120) | `lower(trim(nombre))` |
| categoria | VARCHAR(30) | `ALIMENTACION`, `ACTIVIDAD_FISICA`, `DESCANSO`, `ESTUDIO` |
| frecuencia | VARCHAR(20) | `DIARIA` o `SEMANAL` |
| dias_semana | VARCHAR(20) | ISO 1–7; obligatorio en semanal |
| duracion_dias | INT | nullable; > 0 cuando esté presente |
| activo | BOOLEAN | false al eliminar |
| eliminado_en | TIMESTAMP | soft delete; cierra la programación vigente |
| created_at / updated_at | TIMESTAMP | auditoría |

Índices: `(usuario_id, activo, eliminado_en)`, `(usuario_id, nombre_normalizado)`.

## `habito_programaciones`

`habito_id`, `frecuencia`, `dias_semana`, `vigente_desde`, `vigente_hasta`. Append-only:
nunca se modifica una fila cerrada. Índice `(habito_id, vigente_desde)`. FK
`habito_id` → `habitos(id)` con `ON DELETE RESTRICT` (V5) para conservar el historial.

## `registros_habito`

`habito_id`, `usuario_id`, `fecha`, `cumplido`, `registrado_en`.
Único `(habito_id, fecha)`; índice `(usuario_id, fecha)`. No se borra al editar ni al
eliminar lógicamente el hábito.

## `rachas`

| Campo | Tipo | Regla |
|-------|------|-------|
| id | BIGINT PK | auto |
| usuario_id | BIGINT FK | dueño (relación actual por usuario) |
| habito_id | BIGINT FK | único; 1:1 con `habitos` según MCBD |
| dias_consecutivos | INT | racha actual |
| record_historico | INT | récord histórico |
| ultima_fecha_cumplimiento | DATE | nullable |
| protegida_hasta | DATE | nullable |
| actualizada_en | TIMESTAMP | auditoría |

Índice único `(habito_id)`; FK `habito_id` → `habitos(id)` con `ON DELETE RESTRICT`.

## Invariants

1. Todo hábito pertenece a un usuario; las consultas filtran por el id del JWT.
2. `dias_semana` vacío si `frecuencia=DIARIA`; no vacío si `SEMANAL`.
3. La fecha de cumplimiento se calcula en America/Bogota.
4. Un hábito eliminado no aparece en activos, no acepta registros nuevos y su programación
   vigente queda cerrada.
5. El nombre es único por usuario entre hábitos no eliminados.
6. La racha por hábito conserva su historial: la FK a `habitos` es `ON DELETE RESTRICT`.
