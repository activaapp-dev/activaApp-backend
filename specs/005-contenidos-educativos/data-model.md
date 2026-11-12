# Data Model: Contenidos Educativos

Delta sobre `../000-producto/data-model.md`.

## MongoDB `microcontenidos`

```json
{
  "_id": "ObjectId",
  "titulo": "Hidratación durante el estudio",
  "cuerpo": "Texto completo...",
  "resumen": "Extracto de máximo 150 palabras",
  "categoria": "ALIMENTACION",
  "fuente": "OMS",
  "fuente_url": "https://...",
  "tipo": "TIP",
  "visible_estudiantes": true,
  "activo": true,
  "creado_por": "ADMIN",
  "creado_en": "ISODate",
  "actualizado_en": "ISODate"
}
```

- `categoria`: `ALIMENTACION`, `ACTIVIDAD_FISICA`, `DESCANSO`, `ESTUDIO`.
- `tipo`: `TIP`, `RUTINA`, `CONSEJO`, `MOTIVACIONAL`.
- `fuente` obligatoria para `TIP`, `RUTINA`, `CONSEJO`.
- Índices: `{activo:1,visible_estudiantes:1,categoria:1,creado_en:-1}` y
  `{activo:1,visible_estudiantes:1,tipo:1,creado_en:-1}`; índice de texto en
  `titulo`/`cuerpo` si se usa `$text`.

## MySQL `favoritos` (RF19 opcional)

| Campo | Tipo | Regla |
|-------|------|-------|
| usuario_id | BIGINT FK | CASCADE |
| contenido_id | CHAR(24) | ObjectId de Mongo |
| created_at | TIMESTAMP | auditoría |

PK `(usuario_id, contenido_id)` para idempotencia; índice `(usuario_id, created_at)`.

## Invariantes

1. Solo se exponen documentos con `activo=true` y `visible_estudiantes=true`.
2. El detalle por ID de un documento oculto/inactivo devuelve 404.
3. El resumen nunca supera 150 palabras; el cuerpo completo solo va en el detalle.
4. Un favorito pertenece a un único usuario y no se duplica.
5. `contenido_id` se valida contra Mongo antes de guardar el favorito.
