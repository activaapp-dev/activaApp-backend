# Tasks: Contexto Académico

**Input**: `specs/007-contexto-academico/spec.md` · **Prereqs**: 001 (usuario)

## Phase 1 — Tests

- [ ] T701 [P] [US2] Test modo ALERTA dentro de período
- [ ] T702 [P] [US2] Test RECUPERACION con período próximo (≤3 días)
- [ ] T703 [P] [US2] Test NORMAL sin períodos
- [ ] T704 [P] [US4] Test próximo cambio y rango

## Phase 2 — Implementación

- [ ] T705 [P] Entidad `PeriodoAcademico` + enums `TipoPeriodo`, `ModoAcademico`
- [ ] T706 [P] `PeriodoAcademicoRepository` por usuario y rango
- [ ] T707 [US1] DTOs `PeriodoRequest`, `PeriodoResponse`
- [ ] T708 [US1] `ContextoAcademicoService` CRUD con solapamientos permitidos
- [ ] T709 [US2] `calcularModo(hoy)` con reglas y zona horaria
- [ ] T710 [US3] Mensaje adaptativo y `habitos_minimos`
- [ ] T711 [US4] `ModoResponse` con desde/hasta y próximo cambio
- [ ] T712 [US1-4] `ContextoAcademicoController`
- [ ] T713 [US1-4] Página `CalendarioAcademico` y badge de modo en dashboard
- [ ] T714 [US2] Exponer `periodoAltaCarga(hoy)` para RF36

## Dependencies

T705/T706 → T707 → T708 → T709 → T710 → T711 → T714 → T712 → T713.

## Checkpoint

Modo correcto en los tres escenarios; edición recalcula al instante; período de alta carga
disponible para la racha.
