# Contratos: Hábitos

Base `/api/v1`. Convenciones en `../../000-producto/contracts/api.md`.

## GET `/habitos`

`200` → `[{id,nombre,categoria,frecuencia,dias_semana,duracion_dias,activo,cumplido_hoy}]`.
Solo activos y no eliminados del usuario. Lista vacía → invitación a crear el primero.

## POST `/habitos`

```json
{"nombre":"Caminar 20 min","categoria":"ACTIVIDAD_FISICA","frecuencia":"SEMANAL","dias_semana":"1,3,5","duracion_dias":30}
```

`201` → hábito; mensaje "Hábito creado exitosamente.".
`400` campo faltante/inválido; `409 HABITO_DUPLICADO` "Ya tienes un hábito con ese nombre.".

## PUT `/habitos/{id}`

Mismos campos. `200` → "Hábito actualizado correctamente.".
Conserva registros y programación histórica; `404` si no es del usuario; `409` si el nombre
coincide con otro.

## DELETE `/habitos/{id}`

`204` → "Hábito eliminado correctamente.". Soft delete; conserva registros; cierra la
programación vigente y desactiva recordatorios. El frontend confirma con "¿Estás seguro de
que deseas eliminar este hábito? Esta acción no se puede deshacer.".

## PUT `/habitos/{id}/registros/{fecha}`

```json
{"cumplido":true}
```

`200` → `{habito_id,fecha,cumplido}`; "Cumplimiento registrado.".
Upsert por hábito+fecha; `cumplido=false` desmarca. `400` fecha futura o fuera de 6 meses;
`404` hábito ajeno/eliminado.

## GET `/habitos/{id}/registros?desde=&hasta=`

`200` → `[{fecha,cumplido}]`; máximo 6 meses. Sin registros, lista vacía.
