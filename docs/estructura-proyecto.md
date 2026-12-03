# Estructura del proyecto

Este documento es la fuente única del árbol real de `activaApp-backend/`.

## Convenciones

- Las rutas son relativas a la raíz del repositorio `activaApp-backend/`.
- Se usa `/` como separador, incluso en Windows.
- No se incluyen rutas absolutas ni rutas de una máquina local.
- Se excluyen `.git/`, `backend/target/`, `node_modules/`, `.idea/`, `.vscode/` y artefactos locales.
- Los archivos `.gitkeep` se documentan porque conservan directorios vacíos.
- Después de crear, mover o eliminar archivos o carpetas, actualizar este documento en el mismo cambio.

## Prompt para mantener actualizado este documento

Copiar este prompt al agente cuando terminen de crear, mover o eliminar archivos:

```text
Lee `docs/estructura-proyecto.md`, compara el árbol documentado con el estado real del repositorio usando rutas relativas a la raíz `activaApp-backend/`, excluyendo `.git/`, `backend/target/`, `node_modules/` y artefactos locales. Actualiza el documento para reflejar altas, bajas y movimientos de carpetas o archivos, conserva el formato y las convenciones, y dime exactamente qué cambiaste. No modifiques código fuente, migraciones ni contratos sin autorización explícita.
```

## Ruta canónica del módulo 002

La ruta canónica para Gestión de Hábitos es:

```text
backend/src/main/java/com/activaapp/habito/
```

No usar `backend/src/main/java/com/activaapp/gestionhabitos/` ni `backend/src/main/java/com/activaapp/002-gestion-habitos/` para código Java. El prefijo `002-gestion-habitos/` solo se usa para la carpeta de especificaciones `specs/002-gestion-habitos/`.

## Árbol real

```text
activaApp-backend/
|-- .githooks
|   +-- commit-msg
|-- .github
|   +-- modernize
|       +-- java-upgrade
|           |-- hooks
|           |   +-- scripts
|           |       |-- recordToolUse.ps1
|           |       +-- recordToolUse.sh
|           +-- .gitignore
|-- .opencode
|   +-- commands
|       |-- speckit.analyze.md
|       |-- speckit.checklist.md
|       |-- speckit.clarify.md
|       |-- speckit.constitution.md
|       |-- speckit.converge.md
|       |-- speckit.implement.md
|       |-- speckit.plan.md
|       |-- speckit.specify.md
|       |-- speckit.tasks.md
|       +-- speckit.taskstoissues.md
|-- .specify
|   |-- integrations
|   |   |-- opencode.manifest.json
|   |   +-- speckit.manifest.json
|   |-- memory
|   |   |-- .constitution-template.json
|   |   +-- constitution.md
|   |-- scripts
|   |   +-- bash
|   |       |-- check-prerequisites.sh
|   |       |-- common.sh
|   |       |-- create-new-feature.sh
|   |       |-- resolve-template.sh
|   |       |-- setup-plan.sh
|   |       +-- setup-tasks.sh
|   |-- templates
|   |   |-- checklist-template.md
|   |   |-- constitution-template.md
|   |   |-- plan-template.md
|   |   |-- spec-template.md
|   |   +-- tasks-template.md
|   |-- workflows
|   |   |-- speckit
|   |   |   +-- workflow.yml
|   |   +-- workflow-registry.json
|   |-- .gitignore
|   |-- init-options.json
|   +-- integration.json
|-- backend
|   |-- src
|   |   |-- main
|   |   |   |-- java
|   |   |   |   +-- com
|   |   |   |       +-- activaapp
|   |   |   |           |-- academico
|   |   |   |           |   |-- controller
|   |   |   |           |   |   +-- .gitkeep
|   |   |   |           |   |-- dto
|   |   |   |           |   |   +-- .gitkeep
|   |   |   |           |   |-- entity
|   |   |   |           |   |   +-- .gitkeep
|   |   |   |           |   |-- repository
|   |   |   |           |   |   +-- .gitkeep
|   |   |   |           |   +-- service
|   |   |   |           |       +-- .gitkeep
|   |   |   |           |-- common
|   |   |   |           |   |-- api
|   |   |   |           |   |   |-- .gitkeep
|   |   |   |           |   |   |-- ApiException.java
|   |   |   |           |   |   |-- ApiExceptionHandler.java
|   |   |   |           |   |   |-- BadRequestException.java
|   |   |   |           |   |   |-- ConflictException.java
|   |   |   |           |   |   |-- ErrorResponse.java
|   |   |   |           |   |   |-- NotFoundException.java
|   |   |   |           |   |   |-- TooManyRequestsException.java
|   |   |   |           |   |   +-- UnauthorizedException.java
|   |   |   |           |   |-- config
|   |   |   |           |   |   |-- .gitkeep
|   |   |   |           |   |   |-- AppProperties.java
|   |   |   |           |   |   |-- ClockConfig.java
|   |   |   |           |   |   |-- DevAdminSeeder.java
|   |   |   |           |   |   |-- MongoIndexConfig.java
|   |   |   |           |   |   +-- OpenApiConfig.java
|   |   |   |           |   |-- security
|   |   |   |           |   |   |-- .gitkeep
|   |   |   |           |   |   |-- JwtAuthenticationFilter.java
|   |   |   |           |   |   |-- JwtService.java
|   |   |   |           |   |   |-- RefreshTokenService.java
|   |   |   |           |   |   |-- RestAccessDeniedHandler.java
|   |   |   |           |   |   |-- RestAuthenticationEntryPoint.java
|   |   |   |           |   |   |-- SecurityConfig.java
|   |   |   |           |   |   |-- UsuarioDetailsService.java
|   |   |   |           |   |   +-- UsuarioPrincipal.java
|   |   |   |           |   +-- util
|   |   |   |           |       +-- EmailNormalizer.java
|   |   |   |           |-- contenido
|   |   |   |           |   |-- controller
|   |   |   |           |   |   +-- .gitkeep
|   |   |   |           |   |-- dto
|   |   |   |           |   |   +-- .gitkeep
|   |   |   |           |   |-- entity
|   |   |   |           |   |   +-- .gitkeep
|   |   |   |           |   |-- repository
|   |   |   |           |   |   +-- .gitkeep
|   |   |   |           |   +-- service
|   |   |   |           |       +-- .gitkeep
|   |   |   |           |-- habito
|   |   |   |           |   |-- controller
|   |   |   |           |   |   +-- HabitoController.java
|   |   |   |           |   |-- dto
|   |   |   |           |   |   |-- HabitoCreadoResponse.java
|   |   |   |           |   |   |-- HabitoRequest.java
|   |   |   |           |   |   |-- HabitoResponse.java
|   |   |   |           |   |   |-- RegistroRequest.java
|   |   |   |           |   |   +-- RegistroResponse.java
|   |   |   |           |   |-- entity
|   |   |   |           |   |   |-- Categoria.java
|   |   |   |           |   |   |-- Frecuencia.java
|   |   |   |           |   |   |-- Habito.java
|   |   |   |           |   |   |-- HabitoProgramacion.java
|   |   |   |           |   |   +-- RegistroHabito.java
|   |   |   |           |   |-- repository
|   |   |   |           |   |   |-- HabitoProgramacionRepository.java
|   |   |   |           |   |   |-- HabitoRepository.java
|   |   |   |           |   |   +-- RegistroHabitoRepository.java
|   |   |   |           |   +-- service
|   |   |   |           |       +-- HabitoService.java
|   |   |   |           |-- racha
|   |   |   |           |   |-- controller
|   |   |   |           |   |   +-- .gitkeep
|   |   |   |           |   |-- dto
|   |   |   |           |   |   +-- .gitkeep
|   |   |   |           |   |-- entity
|   |   |   |           |   |   +-- .gitkeep
|   |   |   |           |   |-- repository
|   |   |   |           |   |   +-- .gitkeep
|   |   |   |           |   +-- service
|   |   |   |           |       +-- .gitkeep
|   |   |   |           |-- recordatorio
|   |   |   |           |   |-- controller
|   |   |   |           |   |   +-- .gitkeep
|   |   |   |           |   |-- dto
|   |   |   |           |   |   +-- .gitkeep
|   |   |   |           |   |-- entity
|   |   |   |           |   |   +-- .gitkeep
|   |   |   |           |   |-- repository
|   |   |   |           |   |   +-- .gitkeep
|   |   |   |           |   +-- service
|   |   |   |           |       +-- .gitkeep
|   |   |   |           |-- seguimiento
|   |   |   |           |   |-- controller
|   |   |   |           |   |   +-- .gitkeep
|   |   |   |           |   |-- dto
|   |   |   |           |   |   +-- .gitkeep
|   |   |   |           |   |-- entity
|   |   |   |           |   |   +-- .gitkeep
|   |   |   |           |   |-- repository
|   |   |   |           |   |   +-- .gitkeep
|   |   |   |           |   +-- service
|   |   |   |           |       +-- .gitkeep
|   |   |   |           |-- usuario
|   |   |   |           |   |-- controller
|   |   |   |           |   |   |-- .gitkeep
|   |   |   |           |   |   |-- AuthController.java
|   |   |   |           |   |   +-- UsuarioController.java
|   |   |   |           |   |-- dto
|   |   |   |           |   |   |-- .gitkeep
|   |   |   |           |   |   |-- LoginRequest.java
|   |   |   |           |   |   |-- LoginResponse.java
|   |   |   |           |   |   |-- RefreshRequest.java
|   |   |   |           |   |   |-- TokenResponse.java
|   |   |   |           |   |   +-- UsuarioResponse.java
|   |   |   |           |   |-- entity
|   |   |   |           |   |   |-- .gitkeep
|   |   |   |           |   |   |-- EstadoUsuario.java
|   |   |   |           |   |   |-- RefreshToken.java
|   |   |   |           |   |   |-- Rol.java
|   |   |   |           |   |   +-- Usuario.java
|   |   |   |           |   |-- repository
|   |   |   |           |   |   |-- .gitkeep
|   |   |   |           |   |   |-- RefreshTokenRepository.java
|   |   |   |           |   |   +-- UsuarioRepository.java
|   |   |   |           |   +-- service
|   |   |   |           |       |-- .gitkeep
|   |   |   |           |       +-- AuthService.java
|   |   |   |           +-- ActivaAppApplication.java
|   |   |   +-- resources
|   |   |       |-- db
|   |   |       |   +-- migration
|   |   |       |       |-- V1__schema.sql
|   |   |       |       |-- V2__auth_refresh_and_habits.sql
|   |   |       |       |-- V3__habits_fk_restrict.sql
|   |   |       |       |-- V4__racha_habito_fk_restrict.sql
|   |   |       |       +-- V5__habito_programaciones_fk_restrict.sql
|   |   |       |-- application.yml
|   |   |       +-- application-prod.yml
|   |   +-- test
|   |       |-- java
|   |       |   +-- com
|   |       |       +-- activaapp
|   |       |           |-- ActivaAppApplicationTests.java
|   |       |           |-- F0AuthFlowTest.java
|   |       |           +-- habito
|   |       |               |-- HabitoUs1IntegrationTest.java
|   |       |               +-- HabitoUs2IntegrationTest.java
|   |       +-- resources
|   |           +-- application.yml
|   +-- pom.xml
|-- docs
|   |-- api
|   |   +-- .gitkeep
|   |-- arquitectura
|   |   +-- .gitkeep
|   |-- casos-uso
|   |   +-- .gitkeep
|   |-- requisitos
|   |   +-- .gitkeep
|   |-- estructura-proyecto.md
|   |-- guia-trabajo-equipo.md
|   +-- guia-trabajo-equipo.pdf
|-- infra
|   |-- .gitkeep
|   +-- docker-compose.yml
|-- scripts
|   |-- build-guia-pdf.py
|   +-- setup-git-hooks.sh
|-- specs
|   |-- 000-producto
|   |   |-- contracts
|   |   |   +-- api.md
|   |   |-- data-model.md
|   |   |-- plan.md
|   |   |-- quickstart.md
|   |   |-- research.md
|   |   |-- spec.md
|   |   +-- tasks.md
|   |-- 001-gestion-usuario
|   |   |-- contracts
|   |   |   +-- auth.md
|   |   |-- data-model.md
|   |   |-- plan.md
|   |   |-- quickstart.md
|   |   |-- research.md
|   |   |-- spec.md
|   |   +-- tasks.md
|   |-- 002-gestion-habitos
|   |   |-- contracts
|   |   |   +-- habitos.md
|   |   |-- data-model.md
|   |   |-- plan.md
|   |   |-- quickstart.md
|   |   |-- research.md
|   |   |-- spec.md
|   |   +-- tasks.md
|   |-- 003-seguimiento-progreso
|   |   |-- contracts
|   |   |   +-- seguimiento.md
|   |   |-- data-model.md
|   |   |-- plan.md
|   |   |-- quickstart.md
|   |   |-- research.md
|   |   |-- spec.md
|   |   +-- tasks.md
|   |-- 004-recordatorios-notificaciones
|   |   |-- contracts
|   |   |   +-- recordatorios.md
|   |   |-- data-model.md
|   |   |-- plan.md
|   |   |-- quickstart.md
|   |   |-- research.md
|   |   |-- spec.md
|   |   +-- tasks.md
|   |-- 005-contenidos-educativos
|   |   |-- contracts
|   |   |   +-- contenidos.md
|   |   |-- data-model.md
|   |   |-- plan.md
|   |   |-- quickstart.md
|   |   |-- research.md
|   |   |-- spec.md
|   |   +-- tasks.md
|   |-- 006-administracion-contenidos
|   |   |-- contracts
|   |   |   +-- admin-contenidos.md
|   |   |-- data-model.md
|   |   |-- plan.md
|   |   |-- quickstart.md
|   |   |-- research.md
|   |   |-- spec.md
|   |   +-- tasks.md
|   |-- 007-contexto-academico
|   |   |-- contracts
|   |   |   +-- academico.md
|   |   |-- data-model.md
|   |   |-- plan.md
|   |   |-- quickstart.md
|   |   |-- research.md
|   |   |-- spec.md
|   |   +-- tasks.md
|   |-- 008-racha-habitos
|   |   |-- contracts
|   |   |   +-- racha.md
|   |   |-- data-model.md
|   |   |-- plan.md
|   |   |-- quickstart.md
|   |   |-- research.md
|   |   |-- spec.md
|   |   +-- tasks.md
|   |-- 009-integracion-mvp
|   |   |-- contracts
|   |   |   +-- api.md
|   |   |-- data-model.md
|   |   |-- plan.md
|   |   |-- quickstart.md
|   |   |-- research.md
|   |   +-- spec.md
|   +-- README.md
|-- .env.example
|-- .gitignore
|-- AGENTS.md
+-- CONTRIBUTING.md
```

## Plan de archivos del módulo 002

Estos archivos aún no existen. Se crean solo por iteraciones autorizadas.

| Ruta | Estado | Tarea |
| --- | --- | --- |
| `backend/src/main/java/com/activaapp/habito/entity/Habito.java` | creado | T207 |
| `backend/src/main/java/com/activaapp/habito/entity/Categoria.java` | creado | T207 |
| `backend/src/main/java/com/activaapp/habito/entity/Frecuencia.java` | creado | T207 |
| `backend/src/main/java/com/activaapp/habito/entity/HabitoProgramacion.java` | creado | T207 |
| `backend/src/main/java/com/activaapp/habito/entity/RegistroHabito.java` | creado | T207 |
| `backend/src/main/java/com/activaapp/habito/repository/HabitoRepository.java` | creado | T208 |
| `backend/src/main/java/com/activaapp/habito/repository/HabitoProgramacionRepository.java` | creado | T208 |
| `backend/src/main/java/com/activaapp/habito/repository/RegistroHabitoRepository.java` | creado | T208 |
| `backend/src/main/java/com/activaapp/habito/dto/HabitoCreadoResponse.java` | creado | T211 |
| `backend/src/main/java/com/activaapp/habito/dto/HabitoRequest.java` | creado | T209 |
| `backend/src/main/java/com/activaapp/habito/dto/HabitoResponse.java` | creado | T209 |
| `backend/src/main/java/com/activaapp/habito/dto/RegistroRequest.java` | creado | T209 |
| `backend/src/main/java/com/activaapp/habito/dto/RegistroResponse.java` | creado | T214 |
| `backend/src/main/java/com/activaapp/habito/dto/EstadisticasHabitoResponse.java` | pendiente | T209 |
| `backend/src/main/java/com/activaapp/habito/service/HabitoService.java` | creado | T210-T211, T214 parcial |
| `backend/src/main/java/com/activaapp/habito/controller/HabitoController.java` | creado | T215 parcial US1-US2 |
| `backend/src/test/java/com/activaapp/habito/HabitoUs1IntegrationTest.java` | creado | T201-T202 |
| `backend/src/test/java/com/activaapp/habito/HabitoUs2IntegrationTest.java` | creado | T203 |

Cuando un archivo pase a existir, se agrega al árbol real y se actualiza su estado en esta tabla.
