# Implementation Plan: ActivaApp MVP

**Branch**: `000-producto` | **Date**: 2026-11-11 | **Spec**: [spec.md](./spec.md)

**Input**: `/specs/000-producto/spec.md` (derivado de ERS v2.0 y Casos de Uso v3.0)

## Summary

Construir la línea base de ActivaApp como monolito modular: backend Spring Boot 3 con
paquetes por dominio, seguridad JWT y persistencia híbrida MySQL + MongoDB; frontend React
18 + Vite con una ruta por módulo. La entrega incluye scaffolding compilable, migraciones
Flyway, contratos REST y specs por módulo. La lógica avanzada (comparación mensual, IA)
queda fuera del MVP; el envío push real de RF14 se detalla en `specs/009-integracion-mvp`.

## Technical Context

**Language/Version**: Java 17 (backend), JavaScript ES2022 + JSX (frontend)

**Primary Dependencies**: Spring Boot 3.3.5 (Web, Data JPA, Security, Validation,
Data MongoDB, Actuator), Flyway, springdoc-openapi 2.6, JJWT 0.12.6; React 18,
React Router 6, Vite 5, Axios.

**Storage**: MySQL 8.0 (núcleo transaccional) + MongoDB 7 (micro-contenidos). H2 en modo
MySQL para desarrollo/tests. Migraciones exclusivamente con Flyway.

**Testing**: JUnit 5 + Spring Boot Test + MockMvc + spring-security-test; Vitest +
React Testing Library (cuando una página tenga lógica).

**Target Platform**: Aplicación web responsiva (desktop, tablet, móvil vía navegador).

**Project Type**: Web application (monorepo `backend/` + `frontend/`).

**Performance Goals**: Operaciones principales <3 s (RNF11); 50 usuarios concurrentes
(RNF12); assets optimizados por Vite (RNF13).

**Constraints**: JWT 30 min, BCrypt, Ley 1581, sin offline, sin app nativa, zona horaria
America/Bogota, ventana histórica máxima 6 meses.

**Scale/Scope**: 8 módulos esenciales, ~30 RF, 2 actores (Estudiante, Administrador).

## Constitution Check

*GATE: pasa antes de Fase 0 y se revalida tras el diseño.*

- [x] Spec-first: toda funcionalidad está trazada a RF/HU en `spec.md`.
- [x] Monolito modular: paquetes `usuario`, `habito`, `seguimiento`, `recordatorio`,
      `contenido`, `academico`, `racha`.
- [x] Seguridad: JWT 30 min, BCrypt, roles, errores genéricos, logs sin PII.
- [x] Contratos: `/api/v1`, errores `{code,message}`, OpenAPI generado.
- [x] Test-first para reglas de negocio críticas.
- [x] Simplicidad: IA y comparación mensual fuera del MVP; favoritos y vistos opcionales.

## Project Structure

### Documentation (this feature)

```text
specs/000-producto/
├── spec.md
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/api.md
└── tasks.md
specs/001-gestion-usuario/ ... specs/008-racha-habitos/
```

Convención transversal de pruebas: cada módulo espeja su paquete en `backend/src/test/java/com/activaapp/<modulo>/` (`*IntegrationTest`, `*UnitTest`); tests app-wide/cross-cutting pueden quedar en `backend/src/test/java/com/activaapp/`. Detalle por módulo en su `specs/00X-*/plan.md` y casos en `tasks.md`.

### Source Code (repository root)

```text
backend/
├── pom.xml
└── src/
    ├── main/java/com/activaapp/
    │   ├── ActivaAppApplication.java
    │   ├── common/{api,security}
    │   ├── usuario/{controller,service,repository,entity,dto}
    │   ├── habito/{controller,service,repository,entity,dto}
    │   ├── seguimiento/{controller,service,dto}
    │   ├── recordatorio/{controller,service,repository,entity,dto}
    │   ├── contenido/{controller,service,repository,document,dto}
    │   ├── academico/{controller,service,repository,entity,dto}
    │   └── racha/{controller,service,repository,entity,dto}
    ├── main/resources/{application.yml,db/migration}
    └── test/java/com/activaapp/

frontend/
├── package.json
├── vite.config.js
└── src/
    ├── main.jsx, App.jsx
    ├── components/, context/, lib/, services/, styles/
    └── pages/{auth,dashboard,habitos,seguimiento,recordatorios,contenidos,academico,racha,admin}

infra/docker-compose.yml
docs/{arquitectura,requisitos}
```

**Structure Decision**: Monorepo web con dos despliegues independientes. El backend se
empaqueta como JAR; el frontend como estáticos servidos por Vercel/Nginx. La comunicación
es REST con JWT.

## Phase Plan

### Phase 0 — Research

- Confirmar stack (ERS/Manual Técnico): Spring Boot + React + MySQL + MongoDB.
- Decidir estrategia de historial de hábitos: `habito_programaciones` append-only.
- Push: el plan 009 incluye envío real con VAPID; aquí solo se define la base.
- Decidir recuperación de contraseña: token de un solo uso; correo simulado en dev.

### Phase 1 — Design

- Modelo de datos relacional + colección Mongo (`data-model.md`).
- Contratos REST por módulo (`contracts/api.md`).
- Diseño de seguridad y convenciones de error.
- Rutas y mapa de pantallas del frontend.

### Phase 2 — Implementation

- Setup backend/frontend + infra.
- Fundacional: seguridad, errores, migraciones, layout.
- Módulos en orden de prioridad: usuario → hábitos → seguimiento → recordatorios →
  contenidos/admin → académico → racha.
- Por módulo: implementar tests (TDD cuando aplique) en `backend/src/test/java/com/activaapp/<modulo>/`, luego código, luego verificar `mvn -f backend/pom.xml test`.
- Polish: Swagger, seed demo, CI, documentación.

## Complexity Tracking

| Decisión | Por qué | Alternativa descartada |
|----------|---------|------------------------|
| Dos motores de datos | El ERS exige MongoDB para micro-contenidos y MySQL para transacciones | Un solo motor simplificaría pero incumple la arquitectura definida |
| Monolito modular | Equipo pequeño, un despliegue, límites claros por paquete | Microservicios añadirían costo operativo sin beneficio en el MVP |
| Programación append-only | RF6/RF7 exigen no recalcular historial retroactivamente | Actualizar el hábito en sitio perdería trazabilidad |
