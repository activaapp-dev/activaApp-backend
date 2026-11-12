# Contratos: Seguimiento y Progreso

Base `/api/v1`. Convenciones en `../../000-producto/contracts/api.md`.

## GET `/seguimiento/semana`

`200` → `{desde,hasta,porcentaje_general,por_habito:[{habito_id,nombre,cumplidos,esperados,porcentaje}]}`.
Semana ISO en curso; sin registros → 0% sin error.

## GET `/seguimiento/historial?habito_id=`

`200` → `{desde,hasta,dias:[{fecha,cumplido}]}`.
Rango máximo 6 meses; si la cuenta es nueva, inicia en la fecha de registro. `habito_id`
opcional filtra un hábito; `404` si el hábito no es del usuario.

## Errores

- `400` rango inválido o mayor a 6 meses (se recorta o se rechaza según el parámetro).
- `401` sin token.
- `404` hábito ajeno o inexistente.
