# Data Model: Seguimiento y Progreso

No crea tablas nuevas. Usa el modelo global de `../000-producto/data-model.md`.

## Fuentes de datos

- `registros_habito`: `(habito_id, fecha, cumplido)`; único por hábito+fecha.
- `habitos`: nombre, categoría, frecuencia, activo, eliminado_en.
- `habito_programaciones`: vigencia de frecuencia/días por semana.

## DTOs derivados

### `ResumenSemanal`

```json
{"desde":"2026-11-09","hasta":"2026-11-15","porcentaje_general":71.4,
 "por_habito":[{"habito_id":1,"nombre":"Caminar","cumplidos":5,"esperados":7,"porcentaje":71.4}]}
```

### `Historial`

```json
{"desde":"2026-05-11","hasta":"2026-11-11","dias":[{"fecha":"2026-11-11","cumplido":true}]}
```

## Reglas de cálculo

1. Un registro por hábito+fecha; duplicados no suman.
2. Día sin registro = no cumplido para estadísticas.
3. Esperados = días programados en el rango según la programación vigente.
4. Porcentaje = cumplidos / esperados × 100; 0 si esperados = 0.
5. Semana ISO y corte de día en America/Bogota.
6. Nunca se mezclan registros de usuarios distintos.

## Índices requeridos

- `registros_habito (usuario_id, fecha)`.
- `habito_programaciones (habito_id, vigente_desde)`.
