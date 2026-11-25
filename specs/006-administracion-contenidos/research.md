# Research: Administración de Contenidos

## Decisiones

### D1. Publicación directa

**Decisión**: el administrador publica sin flujo de aprobación.

**Razón**: el ERS no define aprobadores; el equipo es pequeño. Se puede añadir un estado
`BORRADOR` en una fase posterior.

### D2. Visibilidad y activación separadas de eliminación

**Decisión**: `visible_estudiantes` controla exposición; `activo` controla disponibilidad;
eliminar borra el documento.

**Razón**: RF27 exige ocultar/desactivar sin eliminar. RF26 permite eliminar obsoletos.

### D3. Rol en backend

**Decisión**: `@PreAuthorize("hasRole('ADMINISTRADOR')")` en el controlador y pruebas de
403 para estudiantes.

**Razón**: RF28; la UI no es un control de seguridad.

### D4. Fuente obligatoria

**Decisión**: validar `fuente` no vacía para `tip`/`rutina`; `frase` puede no tener fuente.

**Razón**: RF18 y HU-15 CA1; CU18 FA01 muestra nota si falta, pero no se debe publicar un
`tip`/`rutina` sin fuente.

### D5. Sin resumen y con categorías normalizadas

**Decisión**: no persistir `resumen`; guardar `categoria_id` y denormalizar
`categoria_nombre` desde `categorias`.

**Razón**: el modelo de Notion no tiene `resumen`; la vista previa se calcula desde `cuerpo`
y la categoría se mantiene consistente con la colección `categorias`.

## Conflictos

- No hay conflicto directo con ERS; el módulo consume el mismo documento de 005.

## Riesgos

- Eliminar un contenido referenciado por `contenido_visto`: conservar el registro histórico
  y omitir el contenido inexistente en los listados de favoritos/vistos.
- Índices de texto: mantenerlos al actualizar título/cuerpo.
- `categoria_id` sin categoría válida: validar antes de guardar y denormalizar
  `categoria_nombre`.
