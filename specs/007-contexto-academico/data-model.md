# Data Model: Contexto Académico

Delta sobre `../000-producto/data-model.md`.

## `periodos_academicos`

| Campo | Tipo | Regla |
|-------|------|-------|
| id | BIGINT PK | auto |
| usuario_id | BIGINT FK | dueño |
| titulo | VARCHAR(120) | obligatorio |
| tipo | VARCHAR(20) | `EVALUACION`, `ENTREGA`, `OTRO` |
| fecha_inicio | DATE | obligatoria |
| fecha_fin | DATE | obligatoria, ≥ inicio |
| created_at / updated_at | TIMESTAMP | auditoría |

Índice `(usuario_id, fecha_inicio, fecha_fin)`.

## Reglas

1. Los solapamientos se permiten; el modo aplica prioridad.
2. `fecha_inicio <= fecha_fin`.
3. El modo se calcula, no se guarda.
4. Un período solo es visible para su dueño.
5. Eliminar un período no afecta hábitos ni estadísticas.

## Modo académico

```json
{"modo":"ALERTA","mensaje":"Tienes una evaluación hoy","periodo_id":3,"desde":"2026-11-20","hasta":"2026-11-20","proximo_cambio":"2026-11-21","habitos_minimos":1}
```

- `ALERTA`: hoy dentro de `EVALUACION` o `ENTREGA`.
- `RECUPERACION`: un período fuera de `ALERTA` en curso o a ≤3 días.
- `NORMAL`: resto.
- Prioridad: ALERTA > RECUPERACION > NORMAL.
