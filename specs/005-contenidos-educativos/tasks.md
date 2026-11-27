# Tasks: Contenidos Educativos

**Input**: `specs/005-contenidos-educativos/spec.md` · **Prereqs**: F1 (fundacional)

## Phase 1 — Tests

- [X] T501 [P] [US1] Listado solo activos/visibles, filtro por `categoria_id` y estado vacío
- [X] T502 [P] [US1] Búsqueda por palabra clave, paginación y orden por `publicado_en`
- [X] T503 [P] [US1-2] Detalle con fuente, vista previa sin `resumen` y 404 para inactivo/oculto
- [X] T504 [P] [US3] Motivacional determinista (`tipo=frase`) y fallback sin contenido/Mongo caído
- [X] T505 [P] [US4] Favoritos idempotentes, aislados y persistentes (opcional RF19)
- [ ] T506 [P] [US1-3] Mensajes exactos de CU17–CU20/HU-15–HU-18 (pendiente de repo frontend; no crear scaffold en este repo; mensajes de UI delegados al frontend)
- [X] T507 [P] [US5] Vistos idempotentes, persistentes y aislados (opcional RF21)
- [X] T508 [P] [US5] Desmarcar visto no elimina el favorito ni oculta el contenido

## Phase 2 — Implementación

- [X] T509 [P] Documento `Microcontenido`, `Categoria`, índices y seed
- [X] T510 [P] `MicrocontenidoRepository` con búsqueda y paginación
- [X] T511 [US1] DTOs `ContenidoListado`, `ContenidoDetalle`, `PaginaResponse` y `ContenidoMotivacional`
- [X] T512 [US1] `ContenidoService.listar(categoria_id, q, page, size)` (incluye `CategoriaRepository` para validar `categoria_id`)
- [X] T513 [US2] `ContenidoService.detalle(id)` con regla de visibilidad
- [X] T514 [US3] `ContenidoService.motivacional(fecha Bogotá)` con fallback (incluye método en `MicrocontenidoRepository` para consultar frases activas/visibles)
- [X] T515 [US1-3] `ContenidoController` de solo lectura y 403 en `/admin/**`
- [ ] T516 [US1-3] Página Contenidos: tarjetas, "Leer más", filtros, buscador y paginación (pendiente de repo frontend; no crear scaffold en este repo)
- [ ] T517 [US3] Tarjeta motivacional en el panel principal (pendiente de repo frontend; no crear scaffold en este repo)
- [X] T518 [US4] `ContenidoVistoService` y endpoints de favoritos (fase opcional F6)
- [X] T519 [US5] `ContenidoVistoService` y endpoints de vistos (fase opcional F7)

## Dependencies

T509 → T510 → T512 → T513 → T515 → T516. T514 en paralelo tras T510. T518 y T519 tras T515.

## Checkpoint

Estudiante navega contenidos con fuente, detalle, búsqueda y paginación; ningún inactivo es
visible. Favoritos y vistos solo si se ejecutan las fases opcionales.
