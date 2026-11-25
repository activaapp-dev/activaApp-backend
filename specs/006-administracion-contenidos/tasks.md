# Tasks: Administración de Contenidos

**Input**: `specs/006-administracion-contenidos/spec.md` · **Prereqs**: 005 (Mongo)

## Phase 1 — Tests

- [ ] T601 [P] [US3] Test 403 para ESTUDIANTE en todos los endpoints admin
- [ ] T602 [P] [US1] Test validación de campos obligatorios, `categoria_id` y fuente
- [ ] T603 [P] [US2] Test desactivar/ocultar vs eliminar

## Phase 2 — Implementación

- [ ] T604 [US1] DTO `ContenidoRequest` con validaciones
- [ ] T605 [US1] `ContenidoService.crear()` con `publicado_en` y `categoria_nombre`
- [ ] T606 [US1] `ContenidoService.actualizar()`
- [ ] T607 [US2] `ContenidoService.eliminar()` y cambio de visibilidad
- [ ] T608 [US3] `@EnableMethodSecurity` + `@PreAuthorize` en admin
- [ ] T609 [US1-3] `AdminContenidoController` (`/admin/contenidos`)
- [ ] T610 [US1-3] Página `AdminContenidos` con tabla y formulario

## Dependencies

T604 → T605 → T606 → T607 → T609 → T610. T608 antes de T609.

## Checkpoint

Administrador gestiona contenidos; estudiante no puede publicar.
