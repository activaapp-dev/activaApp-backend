# Research: Contenidos Educativos

## Decisiones

### D1. Solo lectura para estudiantes

**Decisión**: endpoints de listado, detalle y motivacional; sin CRUD de contenido.

**Razón**: RF17/RF18/RF20 son de consumo; RF23–RF27 pertenecen al módulo 006. Las rutas
admin devuelven 403 a estudiantes.

### D2. MongoDB con índices de visibilidad

**Decisión**: colección `microcontenidos` con índices
`{activo,visible_estudiantes,categoria,creado_en}` y `{activo,visible_estudiantes,tipo,creado_en}`.

**Razón**: Manual Técnico; filtros y orden eficientes. Los inactivos se excluyen en la
consulta, no en el cliente.

### D3. Resumen de 150 palabras

**Decisión**: guardar `resumen` calculado al publicar y no enviar el cuerpo completo al
listado.

**Razón**: HU-15 CA3 y rendimiento móvil. El detalle entrega el cuerpo completo.

### D4. Búsqueda, paginación y orden en servidor

**Decisión**: `q` sobre título/cuerpo, `page/size` con máximo 50, orden `creado_en` desc.

**Razón**: HU-15/HU-16 CA6/CA9/CA10 y RNF11. El cliente no descarga todo.

### D5. Motivacional determinista

**Decisión**: seleccionar por fecha Bogotá entre contenidos `tipo=MOTIVACIONAL` activos; si
no hay, mensaje predeterminado local.

**Razón**: CU20 y HU-18; evita aleatoriedad no reproducible y funciona sin Mongo.

### D6. Favoritos en MySQL

**Decisión**: tabla `favoritos` con PK `(usuario_id, contenido_id)`, endpoints idempotentes.

**Razón**: RF19 Ideal; el aislamiento y la idempotencia son simples en relacional. No se
meten en el documento Mongo para no mezclar datos por usuario con contenido global.

## Conflictos

| ID | Conflicto | Tratamiento |
|----|-----------|-------------|
| A-8 | RF19 es Ideal | Fase opcional F6, no bloquea el MVP |
| A-9 | "Marcar como visto" no tiene RF | Fuera de alcance |
| A-7 | HU-15 cita CU#12; HU-18 se titula HU-26 | Se usan CU17 y HU-18 canónicos |

## Riesgos

- Búsqueda de texto en Mongo: definir índice de texto o regex acotada; evitar escaneos.
- Contenido sin fuente: rechazar en publicación (006); en lectura mostrar nota.
- Caché: no cachear listados con visibilidad cambiante sin invalidación.
