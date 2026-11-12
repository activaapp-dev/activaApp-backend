# Tasks: Contenidos Educativos

**Input**: `specs/005-contenidos-educativos/spec.md` · **Prereqs**: F1 (fundacional)

## Phase 1 — Tests

- [ ] T501 [P] [US1] Listado solo activos/visibles, filtro por categoría y estado vacío
- [ ] T502 [P] [US1] Búsqueda por palabra clave, paginación y orden descendente
- [ ] T503 [P] [US1-2] Detalle con fuente, resumen ≤150 palabras y 404 para inactivo/oculto
- [ ] T504 [P] [US3] Motivacional determinista y fallback sin contenido/Mongo caído
- [ ] T505 [P] [US4] Favoritos idempotentes, aislados y persistentes (opcional RF19)
- [ ] T506 [P] [US1-3] Mensajes exactos de CU17–CU20/HU-15–HU-18

## Phase 2 — Implementación

- [ ] T507 [P] Documento `Microcontenido`, índices de visibilidad/categoría/fecha y seed
- [ ] T508 [P] `MicrocontenidoRepository` con búsqueda y paginación
- [ ] T509 [US1] DTOs `ContenidoResumen`, `ContenidoDetalle`, `PaginaResponse`
- [ ] T510 [US1] `ContenidoService.listar(categoria, q, page, size)`
- [ ] T511 [US2] `ContenidoService.detalle(id)` con regla de visibilidad
- [ ] T512 [US3] `ContenidoService.motivacional(fecha Bogotá)` con fallback
- [ ] T513 [US1-3] `ContenidoController` de solo lectura y 403 en `/admin/**`
- [ ] T514 [US1-3] Página Contenidos: tarjetas, "Leer más", filtros, buscador y paginación
- [ ] T515 [US3] Tarjeta motivacional en el panel principal
- [ ] T516 [US4] `FavoritoService` y endpoints (fase opcional F6)

## Dependencies

T507 → T508 → T510 → T511 → T513 → T514. T512 en paralelo tras T508. T516 tras T513.

## Checkpoint

Estudiante navega contenidos con fuente, detalle, búsqueda y paginación; ningún inactivo es
visible. Favoritos solo si se ejecuta la fase opcional.
