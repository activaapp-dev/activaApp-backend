# Data Model: Racha de Hábitos

Delta sobre `../000-producto/data-model.md`.

## `rachas`

| Campo | Tipo | Regla |
|-------|------|-------|
| id | BIGINT PK | auto |
| usuario_id | BIGINT FK | único |
| dias_consecutivos | INT | ≥0 |
| record_historico | INT | ≥ dias_consecutivos |
| ultima_fecha_cumplimiento | DATE NULL | último día contado |
| protegida_hasta | DATE NULL | fin del período de alta carga |
| actualizada_en | TIMESTAMP | auditoría |

Índice único `(usuario_id)`.

## Protección derivada

No se crea una tabla propia de protecciones: `protegida_hasta` se calcula desde
`periodos_academicos` (`EVALUACION`/`ENTREGA`) y se cachea en `rachas`. Si se materializa,
usar `(usuario_id, fecha, periodo_id)` con una fila por día protegido.

## Reglas

1. Día contado = al menos un `registro_habito.cumplido=true` o un período de alta carga de 007.
2. La racha se corta en el primer día sin cumplimiento ni protección.
3. `record_historico` nunca disminuye.
4. `protegida_hasta` no puede ser una fecha arbitraria: debe coincidir con el fin de un
   período `EVALUACION`/`ENTREGA` vigente.
5. El día se evalúa en America/Bogota.
6. `RACHA_RIESGO` máximo una vez por día y sujeto al límite de 004.
