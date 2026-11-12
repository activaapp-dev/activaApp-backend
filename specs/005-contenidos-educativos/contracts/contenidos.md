# Contratos: Contenidos Educativos

Base `/api/v1`. Convenciones en `../../000-producto/contracts/api.md`.

## GET `/contenidos?categoria=&q=&page=0&size=20`

`200` → `{items:[{id,titulo,resumen,categoria,fuente,tipo,creado_en}],page,size,total,total_pages}`.
Solo activos y visibles; orden `creado_en` desc; `size` máximo 50; categoría inválida → 400.
Sin resultados → lista vacía (el frontend muestra el mensaje informativo).

## GET `/contenidos/{id}`

`200` → `{id,titulo,cuerpo,categoria,fuente,fuente_url,tipo,creado_en}`.
`404` si no existe, está inactivo u oculto. Sin fuente → nota visible (CU18 FA01).

## GET `/contenidos/motivacional`

`200` → `{id,titulo,cuerpo,fuente}` del motivacional del día; sin contenido → mensaje
predeterminado; Mongo caído → el frontend usa el fallback.

## Favoritos (RF19, opcional)

- `PUT /contenidos/{id}/favorito` → `204`, idempotente.
- `DELETE /contenidos/{id}/favorito` → `204`, no falla si no existía.
- `GET /contenidos/favoritos?page=&size=` → mismo formato del listado.
- Aislado por usuario; 404 si el contenido no está activo/visible.

## Administración

`/admin/contenidos` fuera de alcance; estudiante recibe 403 (RF27).
