# Data Model: Racha de Hábitos

Delta sobre `../000-producto/data-model.md`.

## `rachas`

| Campo | Tipo | Regla |
|-------|------|-------|
| id | BIGINT PK | auto |
| usuario_id | BIGINT FK | único |
| dias_actuales | INT | ≥0 |
| mejor_racha | INT | ≥ dias_actuales |
| ultima_fecha | DATE | último día contado |
| protegida_hasta | DATE | último día protegido |
| actualizado_en | TIMESTAMP | auditoría |

Índice único `(usuario_id)`.

## `protecciones_racha` (si se separa del caché)

`usuario_id`, `fecha` (PK compuesta), `created_at`. Una fila por día protegido; permite
recalcular sin ambigüedad.

## Reglas

1. Día contado = al menos un `registro_habito.cumplido=true` o una protección.
2. La racha se corta en el primer día sin cumplimiento ni protección.
3. `mejor_racha` nunca disminuye.
4. No se protege un día futuro ni dos veces el mismo día.
5. El día se evalúa en America/Bogota.
6. `RACHA_EN_RIESGO` máximo una vez por día y sujeto al límite de 004.
