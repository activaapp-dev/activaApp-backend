# Contratos: Contexto Académico

Base `/api/v1`. Convenciones en `../../000-producto/contracts/api.md`.

## GET `/academico/periodos`

`200` → `[{id,nombre,tipo,fecha_inicio,fecha_fin}]` del usuario, ordenados por inicio.

## POST `/academico/periodos`

```json
{"nombre":"Parcial 2","tipo":"EVALUACION","fecha_inicio":"2026-11-20","fecha_fin":"2026-11-20"}
```

`201`; `400` fechas inválidas o campos faltantes; `409 PERIODO_SOLAPADO`.

## PUT `/academico/periodos/{id}` · DELETE `/academico/periodos/{id}`

`200` actualizado · `204` eliminado. `404` si no es del usuario; `409` si solapa.

## GET `/academico/modo`

`200` → `{modo:"NORMAL|ALERTA|RECUPERACION",mensaje,periodo_id?}`.
Sin períodos → NORMAL. El mensaje se muestra en el panel; no requiere push.
