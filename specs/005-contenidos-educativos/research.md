# Research: Contenidos Educativos

## Decisiones

### D1. Solo lectura para estudiantes

**Decisión**: endpoints de listado, detalle y motivacional; sin CRUD de contenido.

**Razón**: RF17/RF18/RF20 son de consumo; RF24–RF28 pertenecen al módulo 006. Las rutas
admin devuelven 403 a estudiantes.

### D2. MongoDB con índices de visibilidad

**Decisión**: colección `microcontenidos` con índices
`{activo,visible_estudiantes,categoria_id,publicado_en}` y
`{activo,visible_estudiantes,tipo,publicado_en}`.

**Razón**: Manual Técnico; filtros y orden eficientes. Los inactivos/ocultos se excluyen en la
consulta, no en el cliente.

### D3. Sin resumen almacenado

**Decisión**: no persistir `resumen`; usar `cuerpo` (máx. 1000 caracteres) y calcular la vista
previa en el cliente o en el DTO de listado.

**Razón**: el modelo de Notion no tiene `resumen`; evita duplicar información y mantener dos
textos sincronizados.

### D4. Búsqueda, paginación y orden en servidor

**Decisión**: `q` sobre título/cuerpo, `page/size` con máximo 50, orden `publicado_en` desc.

**Razón**: HU-15/HU-16 CA6/CA9/CA10 y RNF11. El cliente no descarga todo.

### D5. Motivacional determinista

**Decisión**: seleccionar por fecha Bogotá entre contenidos `tipo=frase` activos y visibles; si
no hay, mensaje predeterminado local.

**Razón**: CU20 y HU-18; evita aleatoriedad no reproducible y funciona sin Mongo.

### D6. Favoritos y vistos en MySQL

**Decisión**: una tabla `contenido_visto` con PK `(usuario_id, contenido_id)`, `visto_en`
(RF21) y `favorito`/`favorito_en` (RF19); endpoints idempotentes.

**Razón**: el aislamiento y la idempotencia son simples en relacional; se evita un array
ilimitado en el documento Mongo. Una sola fila por usuario/contenido cubre ambas marcas y
permite desmarcar una sin perder la otra.

### D7. Categorías por referencia

**Decisión**: colección `categorias` con `id_categoria`; `microcontenidos` guarda
`categoria_id` y `categoria_nombre`.

**Razón**: coincide con Notion, permite administrar categorías sin migrar un enum y mantiene
lecturas rápidas con el nombre denormalizado.

## Conflictos

| ID | Conflicto | Tratamiento |
|----|-----------|-------------|
| A-8 | RF19 es Ideal | Fase opcional F6, no bloquea el MVP |
| A-9 | RF21 no existía en ERS previa | Se incorporó como Ideal (36 RF) y fase opcional F7 |
| A-7 | HU-15 cita CU#12; HU-18 se titula HU-26 | Se usan CU17 y HU-18 canónicos |

## Riesgos

- Búsqueda de texto en Mongo: definir índice de texto o regex acotada; evitar escaneos.
- Contenido sin fuente: rechazar en publicación (006); en lectura mostrar nota.
- Caché: no cachear listados con visibilidad cambiante sin invalidación.
- Fases opcionales RF19/RF21: no bloquear el MVP; mantenerlas aisladas.
