# ActivaApp Backend — MVP

Backend de ActivaApp: aplicación de seguimiento de hábitos para estudiantes universitarios.

## Stack

| Capa | Tecnología |
|---|---|
| Lenguaje | Java 17 |
| Framework | Spring Boot 3.3.5 (Web, Data JPA, Security, Validation, Actuator) |
| Base relacional | MySQL 8 (Flyway para migraciones), base `activaapp_db` |
| Base documental | MongoDB 7 (microcontenidos), base `activaapp_db` |
| Autenticación | JWT (jjwt 0.12.6) + refresh tokens, BCrypt |
| Documentación API | springdoc-openapi (Swagger UI) |
| Pruebas | JUnit 5 + Spring Boot Test |

## Documentación oficial

| Documento | Ubicación |
|---|---|
| Manual Técnico de Configuración | `PT-MTC-01` (Notion) |
| Manual de Configuración de BD | `PT-MCBD-01` (Notion) |
| Informe General del Sistema | `PT-IGS-01` (Notion) |
| Especificación de Requisitos | `PT-ERS-01` (Notion) |
| Especificaciones por módulo | `specs/000-producto` … `specs/009-integracion-mvp` |
| Estructura del repositorio | `docs/estructura-proyecto.md` |
| Guía de trabajo del equipo | `docs/guia-trabajo-equipo.md` |
| Reglas para contribuir | `CONTRIBUTING.md` · `AGENTS.md` |

## Arquitectura

```
com.activaapp
├── academico/      Contexto académico (períodos, calendario)
├── common/         API de errores, configuración, seguridad, utilidades
├── contenido/      Microcontenidos educativos (MongoDB)
├── habito/         Gestión de hábitos
├── racha/          Rachas y récords
├── recordatorio/   Recordatorios y notificaciones
├── seguimiento/    Registro de cumplimiento y estadísticas
└── usuario/        Registro, autenticación y perfil
```

- API REST bajo `/api/v1`, autenticación stateless con JWT.
- Esquema gestionado exclusivamente por Flyway (`spring.jpa.hibernate.ddl-auto: none`).
- Migraciones en `backend/src/main/resources/db/migration` (forward-only).

## Requisitos

- JDK 17
- Maven 3.9+
- Docker (MySQL 8 y MongoDB 7)

## Puesta en marcha

```bash
# 1. Infraestructura local
docker compose -f infra/docker-compose.yml up -d

# 2. Variables de entorno
cp .env.example .env    # ajustar credenciales

# 3. Compilar y probar
mvn -f backend/pom.xml verify

# 4. Ejecutar
mvn -f backend/pom.xml spring-boot:run
```

- API: http://localhost:8080/api/v1
- Swagger UI: http://localhost:8080/swagger-ui.html
- Health: http://localhost:8080/actuator/health

## Perfiles

| Perfil | Uso | Notas |
|---|---|---|
| (por defecto) | Desarrollo/tests | H2 en memoria `MODE=MySQL`, consola H2 en `/h2-console` |
| `prod` | Producción | MySQL + MongoDB por variables de entorno, sin seed admin, sin exponer token de reset |

## Pruebas

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
mvn -f backend/pom.xml test
```

## Seguridad

- Contraseñas con BCrypt; tokens de refresh/reset almacenados solo como hash.
- Bloqueo de cuenta por intentos fallidos.
- Secretos **exclusivamente** por variables de entorno (`JWT_SECRET`, credenciales de BD).
- Nunca versionar `.env` ni credenciales reales.

## Entrega

- Versión: pendiente de tag `v0.1.0` en `main`.
- Evidencias de revisión: `evidence/` de este paquete; pendiente de copia y commit en `main`.
- Estado detallado: `evidence/CHECKLIST_PROCEDIMIENTO.md`.
- Incidencias resueltas y bloqueos: `evidence/errores-soluciones.md`.

## Licencia

Uso académico — proyecto de la asignatura _(completar)_.
