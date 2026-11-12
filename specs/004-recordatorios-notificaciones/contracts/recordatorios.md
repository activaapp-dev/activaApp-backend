# Contratos: Recordatorios y Notificaciones

Base `/api/v1`. Convenciones en `../../000-producto/contracts/api.md`.

## GET `/recordatorios?habito_id=`

`200` → `[{id,habito_id,mensaje,hora,dias_semana,activo}]`.

## POST `/recordatorios`

```json
{"habito_id":1,"mensaje":"Hora de caminar","hora":"20:30","dias_semana":"1,2,3,4,5","activo":true}
```

`201` → recordatorio; "Recordatorio configurado correctamente.".
`400` por mensaje/hora/días inválidos o hábito ajeno/inactivo. Sin permiso del navegador, el
frontend lo solicita antes de guardar. Si el servicio push no está disponible, `503`.

## PUT `/recordatorios/{id}` · DELETE `/recordatorios/{id}`

`200` actualizado · `204` eliminado. `404` si no es del usuario.

## PATCH `/recordatorios/{id}/estado`

```json
{"activo":false}
```

`200`. Desactivar no elimina; se puede reactivar.

## GET `/recordatorios/preferencias`

`200` → `{notificaciones_activas:true,limite_diario:5}`.

## PUT `/recordatorios/preferencias`

```json
{"notificaciones_activas":true,"limite_diario":5}
```

`200`. `limite_diario` 1–5; fuera de rango `400 LIMITE_INVALIDO` y se conserva el anterior.
Global off detiene todos los envíos de inmediato.

## POST `/recordatorios/suscripciones`

```json
{"endpoint":"https://...","p256dh":"...","auth":"..."}
```

`201` → `{id}`. Idempotente por endpoint; varias suscripciones por usuario.

## DELETE `/recordatorios/suscripciones/{id}`

`204`. Solo el dueño.

## GET `/recordatorios/historial?desde=&hasta=`

`200` → `[{id,tipo,estado,motivo,enviada_en}]`, máximo 6 meses, sin PII.

## Envío

Scheduler cada minuto; omite y registra `GLOBAL_OFF`, `HABITO_OFF`, `SIN_PERMISO`,
`SIN_SUSCRIPCION`, `LIMITE` o `ERROR_PUSH`; envía con el nombre del hábito en el cuerpo.
