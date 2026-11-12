# Contratos: Racha de Hábitos

Base `/api/v1`. Convenciones en `../../000-producto/contracts/api.md`.

## GET `/racha`

`200` → `{dias_actuales,mejor_racha,ultima_fecha,protegida_hoy:false}`.
Sin historial → `{dias_actuales:0,...}` sin error.

## POST `/racha/proteger`

`200` → `{dias_actuales,protegida_hoy:true}`.
Idempotente; `409` si el día ya se cumplió o ya estaba protegido; `400` si se intenta un día
futuro (no se acepta fecha en el cuerpo).

## Alerta

`RACHA_EN_RIESGO` se envía por 004 a las 20:00 Bogotá si no hay cumplimiento ni protección;
respeta el límite diario y no se duplica. No expone un endpoint propio.
