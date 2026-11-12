# Research: Administración de Contenidos

## Decisiones

### D1. Publicación directa

**Decisión**: el administrador publica sin flujo de aprobación.

**Razón**: el ERS no define aprobadores; el equipo es pequeño. Se puede añadir un estado
`BORRADOR` en una fase posterior.

### D2. Visibilidad y activación separadas de eliminación

**Decisión**: `visible_estudiantes` controla exposición; `activo` controla disponibilidad;
eliminar borra el documento.

**Razón**: RF26 exige ocultar/desactivar sin eliminar. RF25 permite eliminar obsoletos.

### D3. Rol en backend

**Decisión**: `@PreAuthorize("hasRole('ADMINISTRADOR')")` en el controlador y pruebas de
403 para estudiantes.

**Razón**: RF27; la UI no es un control de seguridad.

### D4. Fuente obligatoria

**Decisión**: validar `fuente` no vacía para `TIP`, `RUTINA` y `CONSEJO`; motivacional puede
no tener fuente.

**Razón**: RF18 y HU-15 CA1; CU18 FA01 muestra nota si falta, pero no se debe publicar sin
fuente.

## Conflictos

- No hay conflicto directo con ERS; el módulo consume el mismo documento de 005.

## Riesgos

- Eliminar un contenido referenciado por favoritos: borrar en cascada lógica o ignorar
  referencias huérfanas; el listado de favoritos debe omitirlos.
- Índices de texto: mantenerlos al actualizar título/cuerpo.
