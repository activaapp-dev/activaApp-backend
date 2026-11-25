# Contratos: Racha de Hábitos

Base `/api/v1`. Convenciones en `../../000-producto/contracts/api.md`.

## GET `/racha`

`200` → `{dias_consecutivos,record_historico,ultima_fecha_cumplimiento,protegida_hasta,en_riesgo,mensaje}`.
Sin historial → valores en cero/null sin error.

## POST `/racha/proteger`

```json
{"hasta":"2026-11-20"}
```

`200` → `{protegida_hasta:"2026-11-20"}`. Idempotente; `400` si no hay
período de alta carga vigente o `hasta` no coincide con su fin. No se acepta una fecha
arbitraria.

## Alerta

`RACHA_RIESGO` se envía por 004 a las 20:00 Bogotá si no hay cumplimiento ni protección;
respeta el límite diario y no se duplica. No expone un endpoint propio.
