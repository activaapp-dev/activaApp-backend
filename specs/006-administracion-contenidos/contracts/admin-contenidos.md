# Contratos: Administración de Contenidos

Base `/api/v1`. Requiere `ROLE_ADMINISTRADOR`; estudiante → `403`. Convenciones en
`../../000-producto/contracts/api.md`.

## GET `/admin/contenidos?page=&size=&categoria_id=&activo=`

`200` → página con todos los contenidos, incluidos inactivos/ocultos. `categoria_id`
inválido → `400`.

## POST `/admin/contenidos`

```json
{"titulo":"Hidratación","cuerpo":"...","tipo":"tip","categoria_id":"alimentacion","fuente":"OMS","visible_estudiantes":true,"activo":true,"tags":["hidratación"],"url_media":null}
```

`201` → contenido creado con `categoria_nombre` y `publicado_en` asignados por el servidor.
`400` si falta título, cuerpo, `categoria_id` o tipo, o si `tip`/`rutina` no tienen fuente;
`frase` puede no tener fuente. `403` para estudiante.

## PUT `/admin/contenidos/{id}`

Mismos campos; `200` y `publicado_en` se conserva. `404` si no existe.

## PATCH `/admin/contenidos/{id}/visibilidad`

```json
{"visible_estudiantes":false,"activo":true}
```

`200`; el cambio se refleja de inmediato en 005.

## DELETE `/admin/contenidos/{id}`

`204`; deja de existir. `404` si no existe.

## Errores

- `400` validación de campos, `categoria_id` inexistente o tipo inválido.
- `403` rol insuficiente.
- `404` contenido inexistente.
- `503` MongoDB no disponible.
