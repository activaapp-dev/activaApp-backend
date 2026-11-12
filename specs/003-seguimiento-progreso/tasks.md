# Tasks: Seguimiento y Progreso

**Input**: `specs/003-seguimiento-progreso/spec.md` · **Prereqs**: 002 (registros)

## Phase 1 — Tests

- [ ] T301 [P] [US1] Test porcentaje semanal con datos conocidos
- [ ] T302 [P] [US2] Test desglose por hábito
- [ ] T303 [P] [US3] Test ventana de 6 meses y recorte de rango
- [ ] T304 [P] [US3] Test filtro por hábito y aislamiento entre usuarios

## Phase 2 — Implementación

- [ ] T305 [US1] DTO `ResumenSemanal` + consulta de registros de la semana
- [ ] T306 [US2] Cálculo de esperados según programación vigente
- [ ] T307 [US3] `HistorialService` con rango desde fecha de registro
- [ ] T308 [US1-3] `SeguimientoService` unificado
- [ ] T309 [US1-3] `SeguimientoController` (`/semana`, `/historial`)
- [ ] T310 [US1-3] Página `Seguimiento` con tarjetas y lista por hábito

## Dependencies

T305 → T306 → T308 → T309 → T310. T307 en paralelo tras T305.

## Checkpoint

Resumen semanal e historial correctos; ventana de 6 meses respetada.
