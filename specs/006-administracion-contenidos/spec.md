# Feature Specification: Administración de Contenidos

**Feature Branch**: `006-administracion-contenidos` · **Status**: Draft

**Input**: ERS §4.7 y RF24–RF28 · Casos de uso Subsistema 7.

## User Scenarios & Testing

### US1 — Crear y editar micro-contenidos (P1)

1. **Given** sesión ADMINISTRADOR, **When** creo un contenido con título, cuerpo,
   `categoria_id`, tipo y fuente, **Then** se guarda y queda disponible según visibilidad.
2. **Given** un contenido existente, **When** edito su cuerpo, categoría o fuente, **Then**
   se respeta `publicado_en` y se actualiza el documento.

### US2 — Eliminar y clasificar (P1)

1. **Given** un contenido obsoleto, **When** lo elimino, **Then** deja de existir.
2. **Given** un contenido, **When** cambio su categoría o visibilidad, **Then** el cambio
   aplica de inmediato a estudiantes.

### US3 — Restricción por rol (P1)

1. **Given** sesión ESTUDIANTE, **When** intento crear/editar/eliminar contenido, **Then**
   403.
2. **Given** sesión ADMINISTRADOR, **When** accedo al panel, **Then** veo todos los
   contenidos, incluidos inactivos.

### Edge Cases

- Contenido `tip`/`rutina` sin fuente → 400 (no publicable); `frase` puede no tener fuente.
- `categoria_id` inexistente o inválido → 400.
- Desactivar u ocultar sin eliminar → sigue existiendo para admin, oculto para estudiante.
- ID inexistente → 404.

## Requirements

- **FR-001**: CRUD de micro-contenidos solo para ADMINISTRADOR (RF24–RF28).
- **FR-002**: Campos obligatorios del documento: título, cuerpo, `categoria_id` y tipo;
  `publicado_en` lo asigna el servidor. Fuente obligatoria para `tip`/`rutina`.
- **FR-003**: Control de `visible_estudiantes` y `activo` sin eliminar.
- **FR-004**: Listado administrativo incluye inactivos/ocultos.
- **FR-005**: Validación de rol en backend (no solo en UI).
- **FR-006**: `categoria_nombre` se denormaliza desde `categorias` al publicar/editar.

### Key Entities

- **Microcontenido** (Mongo) con `tipo`, `categoria_id`, `categoria_nombre`, `fuente`,
  `visible_estudiantes`, `activo`, `publicado_en`, `tags` y `url_media`.
- **Categoria** (Mongo) con `id_categoria`, `nombre`, `orden` y `activo`.

## Success Criteria

- **SC-001**: Un estudiante recibe 403 en el 100% de endpoints admin.
- **SC-002**: Publicar/ocultar contenido se refleja en <1 minuto.
- **SC-003**: No se puede guardar un `tip`/`rutina` sin fuente.

## Assumptions

- No hay flujo de aprobación por terceros; el administrador publica directamente.
- No se almacena `resumen`; la vista previa se calcula desde `cuerpo`.
- Las categorías viven en la colección `categorias`; `categoria_nombre` se denormaliza.
- La gestión de usuarios administradores se hará en una spec posterior.
