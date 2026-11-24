# Contratos: Contenidos Educativos

Base `/api/v1`. Convenciones en `../../000-producto/contracts/api.md`.

## GET `/contenidos?categoria_id=&q=&page=0&size=20`

`200` → `{items:[{id,titulo,cuerpo,tipo,categoria_id,categoria_nombre,fuente,publicado_en}],page,size,total,total_pages}`.
Solo activos y visibles; orden `publicado_en` desc; `size` máximo 50; `categoria_id` inválido →
400. Sin resultados → lista vacía (el frontend muestra el mensaje informativo). No se devuelve
`resumen`; el frontend calcula la vista previa desde `cuerpo`.

## GET `/contenidos/{id}`

`200` → `{id,titulo,cuerpo,tipo,categoria_id,categoria_nombre,fuente,publicado_en,tags,url_media}`.
`404` si no existe, está inactivo u oculto. Sin fuente en `tip`/`rutina` → nota visible
(CU18 FA01).

## GET `/contenidos/motivacional`

`200` → `{id,titulo,cuerpo,fuente}` de la frase (`tipo=frase`) del día; sin contenido → mensaje
predeterminado; Mongo caído → el frontend usa el fallback.

## Favoritos (RF19, opcional)

- `PUT /contenidos/{id}/favorito` → `204`, idempotente.
- `DELETE /contenidos/{id}/favorito` → `204`, no falla si no existía.
- `GET /contenidos/favoritos?page=&size=` → mismo formato del listado.
- Aislado por usuario; 404 si el contenido no está activo/visible.

## Vistos (RF21, opcional)

- `PUT /contenidos/{id}/visto` → `204`, idempotente; crea/actualiza `visto_en`.
- `DELETE /contenidos/{id}/visto` → `204`, no falla si no estaba visto; no elimina el favorito.
- `GET /contenidos/vistos?page=&size=` → mismo formato del listado.
- Aislado por usuario; 404 si el contenido no está activo/visible; no oculta el contenido.

## Administración

`/admin/contenidos` fuera de alcance; estudiante recibe 403 (RF24–RF28). El payload de
administración usa `tipo` en minúscula (`tip`, `rutina`, `frase`) y `categoria_id`.
