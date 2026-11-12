# Contratos: Administración de Contenidos

Base `/api/v1`. Requiere `ROLE_ADMINISTRADOR`; estudiante → `403`. Convenciones en
`../../000-producto/contracts/api.md`.

## GET `/admin/contenidos?page=&size=&categoria=&activo=`

`200` → página con todos los contenidos, incluidos inactivos/ocultos.

## POST `/admin/contenidos`

```json
{"titulo":"Hidratación","cuerpo":"...","categoria":"ALIMENTACION","fuente":"OMS","tipo":"TIP","visible_estudiantes":true,"activo":true}
```

`201` → contenido creado; `400` si falta título, cuerpo, categoría, tipo o fuente
(TIP/RUTINA/CONSEJO); `403` para estudiante.

## PUT `/admin/contenidos/{id}`

Mismos campos; `200` y `actualizado_en` renovado. `404` si no existe.

## PATCH `/admin/contenidos/{id}/visibilidad`

```json
{"visible_estudiantes":false,"activo":true}
```

`200`; el cambio se refleja de inmediato en 005.

## DELETE `/admin/contenidos/{id}`

`204`; deja de existir. `404` si no existe.

## Errores

- `400` validación de campos.
- `403` rol insuficiente.
- `404` contenido inexistente.
- `503` MongoDB no disponible.
