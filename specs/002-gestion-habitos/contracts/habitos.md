# Contratos: Hábitos

Base `/api/v1`. Convenciones en `../../000-producto/contracts/api.md`.

## GET `/habitos`

`200` → `[{id,nombre,categoria,frecuencia,dias_semana,duracion_dias,activo,cumplido_hoy}]`.
Solo activos y no eliminados del usuario. Lista vacía → `200 []`; el frontend muestra
"Aún no tienes hábitos registrados. ¡Crea tu primer hábito para ver tu progreso!" (CP8).
La API no añade un campo `mensaje`.

## POST `/habitos`

```json
{"nombre":"Caminar 20 min","categoria":"ACTIVIDAD_FISICA","frecuencia":"SEMANAL","dias_semana":"1,3,5","duracion_dias":30}
```

`201`:

```json
{
  "mensaje": "Hábito creado exitosamente.",
  "habito": {
    "id": 1,
    "nombre": "Caminar 20 min",
    "categoria": "ACTIVIDAD_FISICA",
    "frecuencia": "SEMANAL",
    "dias_semana": "1,3,5",
    "duracion_dias": 30,
    "activo": true,
    "cumplido_hoy": false
  }
}
```

`dias_semana` es CSV ISO ordenado y sin duplicados: `""` en `DIARIA`, `1,3,5` en `SEMANAL`.
`DIARIA` con días o `SEMANAL` sin días/duplicados/desorden → `400 FRECUENCIA_INVALIDA`.
`duracion_dias` nullable; si está presente debe ser > 0. El nombre se normaliza con
`lower(trim(nombre))` y los espacios internos se conservan.
`400` campo faltante/inválido; `409 HABITO_DUPLICADO` "Ya tienes un hábito con ese nombre.".

## PUT `/habitos/{id}`

Mismos campos y validaciones. `200` → "Hábito actualizado correctamente.".
Conserva registros y programación histórica: cierra `vigente_hasta` de la programación
vigente y crea una nueva con `vigente_desde = hoy`. `404` si no es del usuario; `409` si el
nombre coincide con otro.

## DELETE `/habitos/{id}`

`204` sin cuerpo; el frontend muestra "Hábito eliminado correctamente." tras la respuesta.
Soft delete; conserva registros; cierra la programación vigente y desactiva recordatorios.
El frontend confirma con "¿Estás seguro de que deseas eliminar este hábito? Esta acción no se
puede deshacer.".

## PUT `/habitos/{id}/registros/{fecha}`

```json
{"cumplido":true}
```

`200` → `{habito_id,fecha,cumplido}`; "Cumplimiento registrado.".
Upsert por hábito+fecha; `cumplido=false` desmarca. El frontend envía hoy en Bogotá por
defecto y puede enviar una fecha pasada dentro de `[hoy.minusMonths(6), hoy]` (backdating).
Fuera de rango → `400 FECHA_FUERA_RANGO`; `404` si el hábito es ajeno o está eliminado.

## GET `/habitos/{id}/registros?desde=&hasta=`

`200` → `[{fecha,cumplido}]`; máximo 6 meses. Sin registros, `200 []`. Permite consultar el
historial de un hábito propio eliminado; `404` solo si el hábito es ajeno.
