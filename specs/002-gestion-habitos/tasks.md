# Tasks: Gestión de Hábitos

**Input**: `specs/002-gestion-habitos/spec.md` · **Prereqs**: 001 (usuario autenticado)

## Phase 1 — Tests

- [x] T201 [P] [US1] Crear: campos obligatorios, categoría/frecuencia/días, nombre duplicado
- [x] T202 [P] [US1] Listar activos con `cumplido_hoy` y estado vacío
- [ ] T203 [P] [US2] Upsert hábito+fecha, desmarcar y días sin registro como no cumplido
- [ ] T204 [P] [US3] Editar conserva registros y programación histórica
- [ ] T205 [P] [US4] Soft delete conserva registros, cierra programación y desactiva recordatorios
- [x] T206 [P] [US1-4] Mensajes exactos de CU04–CU08/HU-04–HU-07 (US1 cubierto)

## Phase 2 — Implementación

- [x] T207 [P] Entidades `Habito`, `HabitoProgramacion`, `RegistroHabito` + enums
- [x] T208 [P] Repositorios por usuario, activos, fecha y programación vigente
- [x] T209 [US1] DTOs `HabitoRequest`, `HabitoResponse`, `RegistroRequest`
- [x] T210 [US1] `HabitoService.listar()` con `cumplido_hoy`
- [x] T211 [US1] `HabitoService.crear()` con nombre único y programación inicial
- [ ] T212 [US3] `HabitoService.editar()` append-only de programación
- [ ] T213 [US4] `HabitoService.eliminar()` soft delete, cierre de programación y desactivar recordatorios
- [ ] T214 [US2] `HabitoService.registrarCumplimiento()` upsert/toggle
- [ ] T215 [US1-4] `HabitoController` (parcial: GET/POST US1)
- [ ] T216 [US1-4] Página Hábitos: lista, formulario, confirmación y toggle diario
- [x] T217 [US4] Migración V3: FKs de hábito, registro y recordatorio a `ON DELETE RESTRICT`
- [x] T218 [US4] Migración V4: racha por hábito con FK `fk_racha_habito` en `ON DELETE RESTRICT`

## Dependencies

T207/T208 → T209 → T210–T214 → T215 → T216.

## Checkpoint

CRUD y cumplimiento diario funcionando; historial intacto tras editar y eliminar; mensajes
exactos.
