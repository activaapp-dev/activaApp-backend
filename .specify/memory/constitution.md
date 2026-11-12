# ActivaApp MVP Constitution

## Core Principles

### I. Spec-First (NON-NEGOTIABLE)

Every feature starts as a written specification derived from the ERS and Casos de Uso
stored in Notion. Order is fixed: `spec.md` → `plan.md` → `tasks.md` → code.
No pull request may implement behavior that is not traceable to an RF (Requisito
Funcional) or HU (Historia de Usuario). Specs live in `specs/NNN-feature/`.

### II. Modular Monolith by Domain

The backend is a single Spring Boot deployable organized as vertical domain packages
(`usuario`, `habito`, `seguimiento`, `recordatorio`, `contenido`, `academico`, `racha`).
Each package owns its controller, service, repository, entities and DTOs. Cross-domain
access happens through services, never through another domain's repository.
The frontend mirrors this with one folder per module under `src/pages/`.

### III. Security and Privacy by Default

JWT HS256 access tokens expire in 30 minutes (RNF7, RNF22). Passwords are stored with
BCrypt cost 10 (RNF8). Every non-public endpoint requires authentication; admin
endpoints require `ROLE_ADMINISTRADOR` (RF27). Logs MUST NOT contain passwords, tokens
or PII (Ley 1581 de 2012, RNF9). All HTTP traffic is assumed HTTPS in production
(RNF10). Generic error messages never reveal whether an email exists (RF2).

### IV. API-First Contracts

All endpoints live under `/api/v1`. Requests and responses use JSON with `snake_case`
for public fields where the ERS defines them. Errors always use the shape
`{"code": "...", "message": "..."}` with user-facing Spanish messages (RNF6).
`/v3/api-docs` and `/swagger-ui.html` are the living contract; `specs/000-producto/contracts/api.md`
is the human-readable index.

### V. Test-First for Business Rules

Any rule with acceptance criteria (password complexity, 5-attempt lockout, streak
calculation, academic mode activation, notification daily limit) MUST have an automated
test written before or alongside the implementation. Tests are JUnit 5 + MockMvc on the
backend and Vitest/React Testing Library on the frontend when a page contains logic.

### VI. Simplicity and MVP Scope (YAGNI)

Only RF marked **Esencial** in the ERS are in the MVP. RF12 (comparación mensual),
RF19 (favoritos) and RF21–RF22 (asistente IA) are explicitly out of scope for this
baseline. Prefer a clear, boring implementation over speculative abstraction.

## Technology Constraints

- **Backend**: Java 17, Spring Boot 3.3.x, Spring Web, Spring Data JPA, Spring Security,
  Validation, Flyway, springdoc-openapi, JJWT 0.12.x.
- **Frontend**: React 18, React Router 6, Vite 5, Axios, plain CSS (no UI kit in MVP).
- **Data**: MySQL 8.0 (transactional core) + MongoDB 7 (micro-contents). H2 in MySQL mode
  for local/test runs without Docker. Schema changes only through Flyway migrations.
- **Platform**: Responsive web application (RNF2), no native mobile app, no offline mode.
- **Time zone**: academic mode and monthly windows are computed in `America/Bogota`.

## Development Workflow

1. `/speckit.specify` — write or update the feature spec from Notion.
2. `/speckit.plan` — produce technical plan and data model.
3. `/speckit.tasks` — generate ordered, testable tasks.
4. Implement tasks; commit per task group.
5. Run `mvn test` (backend) and `npm run build` (frontend) before a PR.
6. Every PR references its RF IDs and spec folder.

Quality gates: no secrets committed, `.env` ignored, tests green, `npm run lint` clean,
Flyway migration is forward-only.

## Governance

This constitution supersedes personal preferences. Amendments require a spec change,
review by at least one teammate and a note in `docs/arquitectura/decision-stack.md`.
Complexity must be justified in the plan's "Complexity Tracking" table.

**Version**: 1.0.0 | **Ratified**: 2026-11-11 | **Last Amended**: 2026-11-11
