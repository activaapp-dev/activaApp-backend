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
|   |   |   |           |   |   +-- .gitkeep
|   |   |   |           |   |-- dto
|   |   |   |           |   |   +-- .gitkeep
|   |   |   |           |   |-- entity
|   |   |   |           |   |   +-- .gitkeep
|   |   |   |           |   |-- repository
|   |   |   |           |   |   +-- .gitkeep
|   |   |   |           |   +-- service
|   |   |   |           |       +-- .gitkeep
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
|   |   |   |           |   |   |-- RecordatorioController.java
|   |   |   |           |   |   +-- SuscripcionController.java
|   |   |   |           |   |-- dto
|   |   |   |           |   |   |-- ActualizarEstadoHabitoRequest.java
|   |   |   |           |   |   |-- ActualizarEstadoRecordatorioRequest.java
|   |   |   |           |   |   |-- ActualizarPreferenciaNotificacionRequest.java
|   |   |   |           |   |   |-- ActualizarRecordatorioRequest.java
|   |   |   |           |   |   |-- CrearRecordatorioRequest.java
|   |   |   |           |   |   |-- NotificacionEnviadaResponse.java
|   |   |   |           |   |   |-- PreferenciaHabitoResponse.java
|   |   |   |           |   |   |-- PreferenciaNotificacionResponse.java
|   |   |   |           |   |   |-- PushSubscriptionRequest.java
|   |   |   |           |   |   |-- PushSubscriptionResponse.java
|   |   |   |           |   |   +-- RecordatorioResponse.java
|   |   |   |           |   |-- entity
|   |   |   |           |   |   |-- EstadoNotificacion.java
|   |   |   |           |   |   |-- MotivoNotificacion.java
|   |   |   |           |   |   |-- NotificacionEnviada.java
|   |   |   |           |   |   |-- PreferenciaHabitoNotificacion.java
|   |   |   |           |   |   |-- PreferenciaNotificacion.java
|   |   |   |           |   |   |-- PushSubscription.java
|   |   |   |           |   |   |-- Recordatorio.java
|   |   |   |           |   |   +-- TipoNotificacion.java
|   |   |   |           |   |-- push
|   |   |   |           |   |   |-- EcUtil.java
|   |   |   |           |   |   |-- VapidKeys.java
|   |   |   |           |   |   |-- VapidProperties.java
|   |   |   |           |   |   +-- WebPushCipher.java
|   |   |   |           |   |-- repository
|   |   |   |           |   |   |-- NotificacionEnviadaRepository.java
|   |   |   |           |   |   |-- PreferenciaHabitoNotificacionRepository.java
|   |   |   |           |   |   |-- PreferenciaNotificacionRepository.java
|   |   |   |           |   |   |-- PushSubscriptionRepository.java
|   |   |   |           |   |   +-- RecordatorioRepository.java
|   |   |   |           |   +-- service
|   |   |   |           |       |-- BitacoraNotificacionService.java
|   |   |   |           |       |-- HabitoLecturaService.java
|   |   |   |           |       |-- HistorialNotificacionService.java
|   |   |   |           |       |-- NotificacionScheduler.java
|   |   |   |           |       |-- PreferenciaNotificacionService.java
|   |   |   |           |       |-- PuedeEnviarService.java
|   |   |   |           |       |-- PushService.java
|   |   |   |           |       |-- RecordatorioService.java
|   |   |   |           |       |-- SchedulingConfig.java
|   |   |   |           |       +-- SuscripcionService.java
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
|   |   |   |           |   |   |-- PasswordResetToken.java
|   |   |   |           |   |   |-- RefreshToken.java
|   |   |   |           |   |   |-- Rol.java
|   |   |   |           |   |   +-- Usuario.java
|   |   |   |           |   |-- repository
|   |   |   |           |   |   |-- .gitkeep
|   |   |   |           |   |   |-- PasswordResetTokenRepository.java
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
|   |   |       |       +-- V5__preferencias_habito_notificacion.sql
|   |   |       |-- application.yml
|   |   |       +-- application-prod.yml
|   |   +-- test
|   |       |-- java
|   |       |   +-- com
|   |       |       +-- activaapp
|   |       |           |-- ActivaAppApplicationTests.java
|   |       |           |-- F0AuthFlowTest.java
|   |   |           +-- recordatorio
|   |   |               |-- NotificacionSchedulerTest.java
|   |   |               |-- PreferenciaNotificacionServiceTest.java
|   |   |               |-- PushServiceTest.java
|   |   |               |-- PuedeEnviarServiceTest.java
|   |   |               |-- PushTestKeys.java
|   |   |               |-- RecordatorioControllerTest.java
|   |   |               |-- RecordatorioServiceTest.java
|   |   |               |-- RecordatorioValidationTest.java
|   |   |               |-- SuscripcionControllerTest.java
|   |   |               |-- SuscripcionServiceTest.java
|   |   |               +-- WebPushCipherTest.java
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
|-- frontend
|   |-- index.html
|   |-- package-lock.json
|   |-- package.json
|   |-- vite.config.js
|   |-- public
|   |   +-- sw.js
|   +-- src
|       |-- App.jsx
|       |-- main.jsx
|       |-- setupTests.js
|       |-- context
|       |   +-- AuthContext.jsx
|       |-- pages
|       |   +-- recordatorios
|       |       |-- RecordatoriosPage.jsx
|       |       +-- RecordatoriosPage.test.jsx
|       |-- services
|       |   |-- api.js
|       |   |-- push.js
|       |   +-- push.test.js
|       +-- styles
|           +-- app.css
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
| `backend/src/main/java/com/activaapp/habito/entity/Habito.java` | pendiente | T207 |
| `backend/src/main/java/com/activaapp/habito/entity/Categoria.java` | pendiente | T207 |
| `backend/src/main/java/com/activaapp/habito/entity/Frecuencia.java` | pendiente | T207 |
| `backend/src/main/java/com/activaapp/habito/entity/RegistroCumplimiento.java` | pendiente | T207 |
| `backend/src/main/java/com/activaapp/habito/entity/CambioProgramacion.java` | pendiente | T207 |
| `backend/src/main/java/com/activaapp/habito/repository/HabitoRepository.java` | pendiente | T208 |
| `backend/src/main/java/com/activaapp/habito/repository/RegistroCumplimientoRepository.java` | pendiente | T208 |
| `backend/src/main/java/com/activaapp/habito/repository/CambioProgramacionRepository.java` | pendiente | T208 |
| `backend/src/main/java/com/activaapp/habito/dto/CrearHabitoRequest.java` | pendiente | T209 |
| `backend/src/main/java/com/activaapp/habito/dto/ActualizarHabitoRequest.java` | pendiente | T209 |
| `backend/src/main/java/com/activaapp/habito/dto/HabitoResponse.java` | pendiente | T209 |
| `backend/src/main/java/com/activaapp/habito/dto/RegistroCumplimientoResponse.java` | pendiente | T209 |
| `backend/src/main/java/com/activaapp/habito/dto/EstadisticasHabitoResponse.java` | pendiente | T209 |
| `backend/src/main/java/com/activaapp/habito/service/HabitoService.java` | pendiente | T210-T214 |
| `backend/src/main/java/com/activaapp/habito/controller/HabitoController.java` | pendiente | T215 |
| `backend/src/test/java/com/activaapp/habito/` | pendiente | T201-T206 |

Cuando un archivo pase a existir, se agrega al árbol real y se actualiza su estado en esta tabla.
