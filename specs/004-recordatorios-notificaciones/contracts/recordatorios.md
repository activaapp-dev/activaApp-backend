# Contratos: Recordatorios y Notificaciones

Base `/api/v1`. Convenciones en `../../000-producto/contracts/api.md`.

## GET `/recordatorios?habito_id=`

`200` → `[{id,habito_id,mensaje,hora,dias_semana,activo}]`.

## POST `/recordatorios`

```json
{"habito_id":1,"mensaje":"Hora de caminar","hora":"20:30","dias_semana":"1,2,3,4,5","activo":true}
```

`201` → recordatorio; "Recordatorio configurado correctamente.".
`400` con el mensaje exacto del campo inválido (ver catálogo). Sin permiso del navegador, el
frontend lo solicita antes de guardar. Si el servicio push no está disponible, `503`.
`dias_semana` usa ISO 1–7; la frecuencia diaria se envía como `"1,2,3,4,5,6,7"`.
Se permiten varios recordatorios por hábito y no hay tope de activos (A-3): un sexto
recordatorio se guarda aunque el límite diario sea 5.

## PUT `/recordatorios/{id}` · DELETE `/recordatorios/{id}`

`200` actualizado · `204` eliminado. `404` si no es del usuario.
La eliminación de un hábito es soft delete y desactiva sus recordatorios
(`recordatorios.activo=false`), sin borrar el historial (CP11.13/CP6.3).

## PATCH `/recordatorios/{id}/estado`

```json
{"activo":false}
```

`200`. Desactivar no elimina; se puede reactivar. Este toggle es individual y no modifica el
estado del hábito (A-12). No muestra mensaje de confirmación (A-15).

## PATCH `/recordatorios/habitos/{habito_id}/estado`

```json
{"activa":false}
```

`200`. Activa o desactiva las notificaciones de todos los recordatorios del hábito sin borrar
ni sobrescribir el estado individual de cada recordatorio. `404` si el hábito no pertenece al
usuario. No muestra mensaje de confirmación (A-12/A-15).

## GET `/recordatorios/preferencias`

`200` → `{notificaciones_activas:true,limite_diario:5}`.

## PUT `/recordatorios/preferencias`

```json
{"notificaciones_activas":true,"limite_diario":5}
```

`200`. `limite_diario` **1–10**, default **5**; fuera de rango `400 LIMITE_INVALIDO` con
"El límite debe estar entre 1 y 10." y se conserva el anterior (A-7). El cambio aplica de
inmediato al siguiente envío (A-6). Global off detiene todos los envíos sin sobrescribir los
estados de hábito y recordatorio (A-13). No muestra confirmación al guardar (A-15).

## Catálogo de mensajes

| Caso | Mensaje exacto |
|------|----------------|
| Recordatorio creado | `Recordatorio configurado correctamente.` |
| Campo obligatorio faltante | `Este campo es obligatorio.` |
| Hora inválida | `Ingresa una hora válida en formato HH:MM.` |
| Días vacíos | `Selecciona al menos un día.` |
| Mensaje demasiado largo | `El mensaje no puede superar los 140 caracteres.` |
| Límite fuera de rango | `El límite debe estar entre 1 y 10.` |

Los toggles, la actualización, la eliminación y el guardado del límite no agregan textos
nuevos; el estado visible en la UI es la confirmación (A-5/A-15).

## POST `/recordatorios/push-subscription`

```json
{"endpoint":"https://...","p256dh":"...","auth":"..."}
```

`201` → `{id}`. Idempotente por endpoint; varias suscripciones por usuario. La clave pública
VAPID se entrega al frontend mediante `VITE_VAPID_PUBLIC_KEY`.

## GET `/recordatorios/historial?desde=&hasta=`

`200` → `[{id,tipo,estado,motivo,enviada_en}]`, máximo 6 meses, sin PII.

## Envío

Scheduler cada minuto. Un recordatorio se envía solo si se cumple:

```text
preferencias_notificacion.notificaciones_activas
  AND preferencias_habito_notificacion.activa
  AND recordatorios.activo
```

Si falta cualquiera de los tres, se omite con `GLOBAL_OFF` o `HABITO_OFF` según corresponda.
El scheduler atiende por `hora` ascendente y, en empate, por ID de recordatorio ascendente;
las omisiones se registran y no se reprograman para el mismo día (A-10). También omite y
registra `SIN_PERMISO`, `SIN_SUSCRIPCION`, `LIMITE` o `ERROR_PUSH`; el payload incluye el
mensaje configurado y el nombre del hábito. El conteo diario usa 00:00 `America/Bogota`
(`ClockConfig.APP_ZONE`), sin DST, y solo consume `ENVIADA` (A-9).
