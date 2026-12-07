# Data Model: Contenidos Educativos

Delta sobre `../000-producto/data-model.md`.

## MongoDB `microcontenidos`

```json
{
  "_id": "ObjectId",
  "id_contenido": "string",
  "titulo": "Hidratación durante el estudio",
  "cuerpo": "Texto completo...",
  "tipo": "tip",
  "categoria_id": "alimentacion",
  "categoria_nombre": "Alimentación",
  "fuente": "OMS",
  "activo": true,
  "visible_estudiantes": true,
  "publicado_en": "ISODate",
  "tags": ["hidratación", "agua"],
  "url_media": null
}
```

- `tipo`: `tip`, `rutina` o `frase` (minúsculas, como Notion).
- `fuente`: obligatoria para `tip` y `rutina`; opcional para `frase`.
- `categoria_id` referencia `categorias.id_categoria`; `categoria_nombre` se denormaliza.
- `visible_estudiantes` es independiente de `activo`.
- No se almacena `resumen`; la vista previa del listado se calcula desde `cuerpo`.
- Límites: `titulo` ≤120 caracteres; `cuerpo` ≤1000 caracteres.
- Índices: `{activo:1,visible_estudiantes:1,categoria_id:1,publicado_en:-1}`,
  `{activo:1,visible_estudiantes:1,tipo:1,publicado_en:-1}`; índice de texto en
  `titulo`/`cuerpo` si se usa `$text`.

## MongoDB `categorias`

```json
{
  "_id": "ObjectId",
  "id_categoria": "alimentacion",
  "nombre": "Alimentación",
  "descripcion": "Contenido sobre alimentación saludable",
  "icono_url": "https://...",
  "orden": 1,
  "activo": true,
  "total_contenidos": 12
}
```

- `id_categoria` es la referencia usada por `microcontenidos.categoria_id`.
- `nombre` se copia a `microcontenidos.categoria_nombre` al publicar/editar.
- Índice único en `id_categoria`; índice `{activo:1,orden:1}`.

## MySQL `contenido_visto` (RF19 y RF21, opcional)

| Campo | Tipo | Regla |
|-------|------|-------|
| usuario_id | BIGINT FK usuarios | dueño del registro |
| contenido_id | VARCHAR(24) | ObjectId de Mongo |
| visto_en | TIMESTAMP NULL | RF21; null = no visto |
| favorito | BOOLEAN | default false (RF19) |
| favorito_en | TIMESTAMP NULL | cuándo se marcó favorito |

PK `(usuario_id, contenido_id)` para idempotencia y unicidad. Índices:
`(usuario_id, visto_en)` y `(usuario_id, favorito)`.

En el MCBD, esta tabla se llama `CONTENIDO_VISTO`; en este repositorio se implementa como
`contenido_visto` con columnas físicas `usuario_id` y `contenido_id`. La V2 aplicada crea
`favoritos`; este diseño se aplica en la migración V6 (no editar V1–V5).

## Invariantes

1. Solo se exponen documentos con `activo=true` y `visible_estudiantes=true`.
2. El detalle por ID de un documento oculto/inactivo devuelve 404.
3. No existe `resumen`; el `cuerpo` completo solo se envía en el detalle y la vista previa se
   calcula en el cliente o en el DTO de listado.
4. Un registro de `contenido_visto` pertenece a un único usuario y contenido; no se duplica.
5. `contenido_id` se valida contra Mongo antes de guardar el visto/favorito.
6. Marcar/desmarcar visto o favorito es idempotente; desmarcar visto no elimina el favorito y
   viceversa.
7. `visible_estudiantes=false` se comporta como oculto para estudiantes.
