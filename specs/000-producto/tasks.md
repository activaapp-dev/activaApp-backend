---
description: "Task list for ActivaApp MVP baseline"
---

# Tasks: ActivaApp MVP

**Input**: `specs/000-producto/` (spec, plan, data-model, contracts)

**Prerequisites**: plan.md, spec.md, data-model.md, contracts/api.md

**Tests**: obligatorios para reglas de negocio críticas (RF1, RF2, RF33–RF35).

## Phase 1: Setup

- [ ] T001 Crear monorepo `backend/` + `frontend/` + `infra/` + `docs/`
- [ ] T002 [P] Inicializar Spring Boot 3.3 (pom.xml, application.yml, ActivaAppApplication)
- [ ] T003 [P] Inicializar React 18 + Vite 5 (package.json, vite.config.js, index.html)
- [ ] T004 [P] Configurar ESLint, .editorconfig y .vscode
- [ ] T005 [P] Crear `docker-compose.yml` con MySQL 8 y MongoDB 7

## Phase 2: Foundational (bloquea todos los módulos)

- [ ] T006 Crear migración Flyway `V1__schema.sql` con todas las tablas del data-model
- [ ] T007 [P] Implementar `common/api` (ErrorResponse, ApiExceptionHandler, excepciones)
- [ ] T008 [P] Implementar `common/security` (JwtConfig, JwtService, SecurityConfig, converter de rol)
- [ ] T009 Configurar CORS, actuator health y springdoc
- [ ] T010 [P] Crear `AuthContext`, `api.js` y layout protegido en frontend
- [ ] T011 [P] Crear seed de administrador de desarrollo

**Checkpoint**: backend arranca, Swagger responde, login/registro base funcionan.

## Phase 3: US1 — Registro, login y recuperación (P1) 🎯 MVP

- [ ] T012 [P] [US1] Test de registro: email normalizado, duplicado 409, doble envío
- [ ] T013 [P] [US1] Test de login: credenciales genéricas, 5 intentos, bloqueo 15 min
- [ ] T014 [US1] Entidad `Usuario`, repositorio y `AuthService`
- [ ] T015 [US1] `AuthController`: register/login/forgot/reset
- [ ] T016 [US1] Páginas `Login`, `Register`, `ForgotPassword`, `ResetPassword`
- [ ] T017 [US1] `PerfilController` GET `/usuarios/me`

## Phase 4: US2 — Gestión de hábitos (P1)

- [ ] T018 [P] [US2] Entidades `Habito`, `HabitoProgramacion`, `RegistroHabito`
- [ ] T019 [US2] `HabitoService`: CRUD con soft delete y versionado de programación
- [ ] T020 [US2] `HabitoController`: listar, crear, editar, eliminar, registrar cumplimiento
- [ ] T021 [P] [US2] Test de idempotencia de registro por hábito+fecha
- [ ] T022 [US2] Página `Habitos` con alta, edición y check diario

## Phase 5: US3 — Seguimiento y progreso (P1)

- [ ] T023 [US3] `SeguimientoService`: resumen semanal y por hábito
- [ ] T024 [US3] Historial con ventana máxima de 6 meses desde la fecha de registro
- [ ] T025 [US3] `SeguimientoController` + página `Seguimiento`

## Phase 6: US4 — Recordatorios y notificaciones (P2)

- [ ] T026 [P] [US4] Entidades `Recordatorio`, `PreferenciaNotificacion`, `NotificacionEnviada`, `PushSubscription`
- [ ] T027 [US4] `RecordatorioService`: CRUD, preferencias y límite diario
- [ ] T028 [US4] `RecordatorioController` + página `Recordatorios`
- [ ] T029 [P] [US4] Test de límite diario (máximo 5/configurable)

## Phase 7: US5/US6 — Contenidos y administración (P2)

- [ ] T030 [P] [US5] Documento Mongo `Microcontenido` + repositorio
- [ ] T031 [US5] `ContenidoService` + endpoints de estudiante (categoría, motivacional)
- [ ] T032 [US6] `AdminContenidoController` con `@PreAuthorize("hasRole('ADMINISTRADOR')")`
- [ ] T033 [P] [US6] Test 403 para estudiante en endpoints admin
- [ ] T034 [US5/US6] Páginas `Contenidos` y `AdminContenidos`

## Phase 8: US7 — Contexto académico (P2)

- [ ] T035 [P] [US7] Entidad `PeriodoAcademico` + repositorio
- [ ] T036 [US7] `ContextoAcademicoService`: CRUD y cálculo Normal/Alerta/Recuperación
- [ ] T037 [US7] `ContextoAcademicoController` + página `CalendarioAcademico`
- [ ] T038 [P] [US7] Test de activación de modo y próximo cambio

## Phase 9: US8 — Racha de hábitos (P2)

- [ ] T039 [P] [US8] Entidad `Racha` + repositorio
- [ ] T040 [US8] `RachaService`: cálculo consecutivo, récord, riesgo y protección
- [ ] T041 [US8] `RachaController` + página `Racha`
- [ ] T042 [P] [US8] Tests de racha, ruptura y protección en alta carga

## Phase 10: Polish

- [ ] T043 [P] Seed demo (hábitos, contenidos, período académico)
- [ ] T044 [P] Documentar endpoints en `docs/api` y README
- [ ] T045 [P] CI GitHub Actions (mvn test + npm build)
- [ ] T046 Verificar `quickstart.md` de punta a punta
- [ ] T047 Revisar logs sin PII y mensajes de error RNF6

## Dependencies

- Setup → Foundational → US1 → (US2 → US3) y en paralelo (US4, US5/US6, US7, US8).
- US3 depende de US2 (registros). US8 depende de US2 y US7 (protección).
- Polish depende de todos los módulos deseados.

## Parallel Opportunities

- T002/T003/T004/T005 en paralelo.
- US4, US5/US6, US7 pueden desarrollarse en paralelo tras Foundational.
- Tests marcados [P] en archivos independientes.

## MVP First

1. Setup + Foundational.
2. US1 (registro/login) → demo.
3. US2 + US3 (hábitos y progreso) → demo del núcleo.
4. Resto de módulos esenciales → demo completa.
