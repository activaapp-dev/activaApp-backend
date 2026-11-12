# Feature Specification: Administración de Contenidos

**Feature Branch**: `006-administracion-contenidos` · **Status**: Draft

**Input**: ERS §4.7 y RF23–RF27 · Casos de uso Subsistema 7.

## User Scenarios & Testing

### US1 — Crear y editar micro-contenidos (P1)

1. **Given** sesión ADMINISTRADOR, **When** creo un contenido con título, cuerpo, categoría
   y fuente, **Then** se guarda y queda disponible según visibilidad.
2. **Given** un contenido existente, **When** edito su cuerpo o fuente, **Then** se
   actualiza `actualizadoEn`.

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

- Contenido sin fuente → 400 (no publicable).
- Categoría inválida → 400.
- Desactivar sin eliminar → sigue existiendo para admin, oculto para estudiante.
- ID inexistente → 404.

## Requirements

- **FR-001**: CRUD de micro-contenidos solo para ADMINISTRADOR.
- **FR-002**: Campos obligatorios: título, cuerpo, categoría, fuente, tipo.
- **FR-003**: Control de visibilidad y activación sin eliminar.
- **FR-004**: Listado administrativo incluye inactivos/ocultos.
- **FR-005**: Validación de rol en backend (no solo en UI).

### Key Entities

- **Microcontenido** (Mongo) con `visibleEstudiantes`, `activo`, `creadoPor`.

## Success Criteria

- **SC-001**: Un estudiante recibe 403 en el 100% de endpoints admin.
- **SC-002**: Publicar/ocultar contenido se refleja en <1 minuto.
- **SC-003**: No se puede guardar un contenido sin fuente.

## Assumptions

- No hay flujo de aprobación por terceros; el administrador publica directamente.
- La gestión de usuarios administradores se hará en una spec posterior.
