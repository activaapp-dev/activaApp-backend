# Tasks: Racha de Hábitos

**Input**: `specs/008-racha-habitos/spec.md` · **Prereqs**: 002 (registros), 007 (períodos)

## Phase 1 — Tests

- [ ] T801 [P] [US1] Test racha consecutiva y récord
- [ ] T802 [P] [US1] Test ruptura por día sin cumplimiento
- [ ] T803 [P] [US2] Test `en_riesgo` con hábitos pendientes
- [ ] T804 [P] [US4] Test protección automática durante período de alta carga

## Phase 2 — Implementación

- [ ] T805 [P] Entidad `Racha` + `RachaRepository`
- [ ] T806 [US1] `RachaService.calcular()` desde registros y zona horaria
- [ ] T807 [US1] Actualización de récord histórico
- [ ] T808 [US2] `evaluarRiesgo()` y encolado de notificación
- [ ] T809 [US3] Mensaje empático de reinicio
- [ ] T810 [US4] `protegerHasta()` integrado con `ContextoAcademicoService` y validación de período
- [ ] T811 [US1-4] `RachaController` (`GET /racha`, `POST /racha/proteger`)
- [ ] T812 [US1-4] Página `Racha` y tarjeta en dashboard

## Dependencies

T805 → T806 → T807 → T808 → T810 → T811 → T812. T809 en paralelo tras T807.

## Checkpoint

Racha correcta, récord persistente, protección automática efectiva en alta carga.
