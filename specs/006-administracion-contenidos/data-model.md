# Data Model: Administración de Contenidos

Usa las colecciones `microcontenidos` y `categorias` de
`../005-contenidos-educativos/data-model.md` y el modelo global de
`../000-producto/data-model.md`.

## Campos administrados

| Campo | Regla |
|-------|-------|
| id_contenido | string/ObjectId; generado por Mongo |
| titulo | obligatorio, ≤120 caracteres |
| cuerpo | obligatorio, ≤1000 caracteres |
| categoria_id | obligatorio; referencia `categorias.id_categoria` |
| categoria_nombre | denormalizado desde `categorias.nombre` |
| fuente | obligatoria para `tip`/`rutina`; opcional para `frase` |
| tipo | `tip`, `rutina` o `frase` (minúsculas) |
| activo | booleano, default true |
| visible_estudiantes | booleano, default true; independiente de `activo` |
| publicado_en | timestamp UTC; asignado por el servidor |
| tags | array<string> opcional |
| url_media | string o null; URL de imagen/video corto |

## Reglas

1. No se almacena `resumen`; la vista previa se calcula desde `cuerpo`.
2. `categoria_id` se valida contra `categorias`; `categoria_nombre` se copia al
   publicar/editar.
3. `fuente` no puede quedar vacía en `tip`/`rutina`; en `frase` es opcional.
4. Eliminar borra el documento; desactivar/ocultar no.
5. El listado admin incluye todos; el de estudiante solo activos y visibles.
6. Los índices de 005 se mantienen al actualizar.
7. `publicado_en` se asigna en el servidor con reloj America/Bogota; no se acepta del cliente.

## Auditoría

- No se persisten `creado_por`, `creado_en` ni `actualizado_en`.
- Registrar en logs la acción administrativa y el id del contenido, sin PII de estudiantes.
