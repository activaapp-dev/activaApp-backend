
# 1. Propósito y alcance

ActivaApp es una aplicación web para estudiantes que convierte conocimiento sobre hábitos
saludables en acciones diarias. El MVP se construye como un **monolito modular** con backend
Spring Boot y frontend React, persistencia híbrida MySQL + MongoDB y autenticación JWT.

Esta guía explica cómo leer las especificaciones, preparar el entorno, implementar un módulo,
probar, registrar cambios y abrir un pull request sin romper el trabajo de los demás.

## 1.1 Qué incluye el MVP

| Fase | Módulo | Spec | Paquete backend | Depende de |
|------|--------|------|-----------------|------------|
| F0 | Fundacional | `000`, `009` | `common` | — |
| F1 | Usuario | `001` | `usuario` | F0 |
| F2 | Hábitos | `002` | `habito` | F1 |
| F3 | Recordatorios | `004` | `recordatorio` | F2 |
| F4 | Contenidos | `005` | `contenido` | F0 |
| F5 | Endurecimiento y E2E | `009` | transversal | F2, F3, F4 |
| F6 | Favoritos (opcional) | `005` | `contenido` | F5 |

## 1.2 Qué queda fuera del MVP

- Módulos `003` seguimiento, `006` administración de contenidos, `007` contexto académico y
  `008` racha.
- Asistente de IA, comparación mensual, app nativa, modo offline y login social.
- Favoritos solo si se ejecuta la fase opcional F6.

# 2. Arquitectura y mapa del repositorio

```text
backend/src/main/java/com/activaapp/
├── common/{api,config,security,util}   # transversal, dueño compartido
├── usuario/{controller,service,repository,entity,dto}
├── habito/{controller,service,repository,entity,dto}
├── recordatorio/{controller,service,repository,entity,dto,push}
└── contenido/{controller,service,repository,document,dto}

backend/src/main/resources/
├── application.yml
├── application-prod.yml
└── db/migration/{V1__schema.sql,V2__...sql}

backend/src/test/java/com/activaapp/
frontend/                                # React 18 + Vite 5
├── public/sw.js                        # service worker push
infra/docker-compose.yml
specs/                                   # fuente de verdad funcional
docs/                                    # documentación del proyecto
scripts/                                 # utilidades del equipo
```

Reglas estructurales:

- Cada módulo es dueño de sus controladores, servicios, repositorios, entidades y DTOs.
- `common/` contiene solo código transversal: errores, seguridad, configuración y utilidades.
- `009-integracion-mvp` no redefine reglas de módulo; coordina integración, migraciones y E2E.
- El frontend consumirá `/api/v1`; no se accede directo a la base de datos.

# 3. Requisitos y puesta en marcha

## 3.1 Herramientas

- JDK 17.
- Maven 3.9 o superior.
- Git.
- Docker Desktop (opcional, para MySQL 8 y MongoDB 7).
- Node 20 o superior para `frontend/`.

## 3.2 Variables de entorno

Copiar `.env.example` a `.env` y ajustar valores locales. **Nunca** subir `.env` al
repositorio.

```bash
cp .env.example .env
```

Variables importantes:

| Variable | Uso |
|----------|-----|
| `JWT_SECRET` | Firma de tokens; mínimo 32 caracteres |
| `JWT_EXPIRES_MIN` | Vigencia del access token; por defecto 30 |
| `JWT_REFRESH_DAYS` | Vigencia del refresh token; por defecto 7 |
| `SPRING_DATASOURCE_*` | Conexión MySQL en perfil `prod` |
| `SPRING_DATA_MONGODB_URI` | Conexión MongoDB |
| `APP_CORS_ORIGINS` | Origen permitido del frontend |
| `APP_SEED_ADMIN` | Crea el administrador de desarrollo |

## 3.3 Arranque backend en desarrollo

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
mvn -f backend/pom.xml test
mvn -f backend/pom.xml spring-boot:run
```

Por defecto el backend usa H2 en memoria y no requiere MySQL ni MongoDB para arrancar.
El administrador de desarrollo se crea automáticamente:

```text
Correo: admin@activaapp.local
Contraseña: Admin1234
```

## 3.4 Arranque con Docker Compose

```bash
cd infra
docker compose up -d
```

Para usar MySQL y MongoDB del Compose, cargar las variables y arrancar con perfil `prod`:

```bash
set -a
source .env
set +a
SPRING_PROFILES_ACTIVE=prod mvn -f backend/pom.xml spring-boot:run
```

## 3.5 URLs útiles

| Recurso | URL |
|---------|-----|
| API | `http://localhost:8080/api/v1` |
| Swagger UI | `http://localhost:8080/swagger-ui.html` |
| OpenAPI JSON | `http://localhost:8080/v3/api-docs` |
| Health | `http://localhost:8080/actuator/health` |
| H2 Console (dev) | `http://localhost:8080/h2-console` |

## 3.6 Activar el hook de commits

Ejecutar una vez por clon:

```bash
./scripts/setup-git-hooks.sh
```

# 4. Flujo de trabajo spec-driven

## 4.1 Orden de lectura obligatorio

Antes de escribir código:

1. `specs/000-producto/spec.md` y `specs/000-producto/plan.md`.
2. `specs/009-integracion-mvp/spec.md` y `specs/009-integracion-mvp/plan.md`.
3. La spec, plan, research, data-model y contratos del módulo asignado.
4. `specs/000-producto/contracts/api.md` y `specs/009-integracion-mvp/contracts/api.md`.

## 4.2 Jerarquía de la verdad

1. **ERS v2.0** es normativo.
2. Los **Casos de Uso** y las **Historias de Usuario** detallan flujos y mensajes.
3. Si hay contradicción, prevalece el ERS y la decisión se registra en
   `specs/009-integracion-mvp/research.md` (conflictos A-1 a A-10).
4. Nunca resolver una contradicción en silencio ni inventar mensajes.

## 4.3 Contrato primero

- Si un endpoint cambia, primero se actualiza el contrato del módulo y el contrato global.
- Los mensajes visibles se copian literalmente de CU/HU.
- Los códigos `code` son estables para las pruebas; no cambiarlos sin coordinar.
- El contrato define método, ruta, request, response, códigos HTTP y mensajes.

## 4.4 Ciclo de trabajo

```text
leer specs → crear rama → escribir pruebas → implementar → verificar → PR → revisión → merge
```

Reglas del ciclo:

- No implementar directo en `main`.
- Una rama por módulo o corrección; evitar ramas gigantes.
- Antes de pedir revisión, sincronizar con `main`.
- Un PR debe poder explicarse en una frase y tener pruebas.

# 5. Reglas de oro

## 5.1 Código compartido

- `common/` es de todos, pero **no se modifica sin PR coordinado**.
- Cambios en seguridad, errores o configuración global requieren revisión del dueño de
  `common`.
- No duplicar utilidades de `common` dentro de un módulo.

## 5.2 Base de datos y migraciones

- `V1__schema.sql` y `V2__auth_refresh_and_habits.sql` están aplicadas: **no se editan**.
- Cada cambio de esquema crea una migración nueva: `V3__...`, `V4__...`.
- Coordinar el número de migración antes de abrir el PR para evitar colisiones.
- Las migraciones deben funcionar en MySQL 8 y H2 `MODE=MySQL`, desde una base limpia.
- No borrar columnas ni datos sin una estrategia de migración y aprobación.

## 5.3 Seguridad y propiedad

- El `usuario_id` se toma del JWT, nunca del cuerpo o de un parámetro.
- Recurso de otro usuario: `404`, no `403`.
- Rol insuficiente: `403`.
- Sin token o token inválido: `401`.
- No registrar contraseñas, tokens, claves push ni datos personales.
- Usar BCrypt para contraseñas y hash para tokens de refresh/recuperación.

## 5.4 Fechas y zonas horarias

- Toda fecha de negocio usa `America/Bogota`.
- Inyectar el bean `Clock`; no usar `LocalDateTime.now()` directamente.
- El límite diario de notificaciones se reinicia a las 00:00 de Bogotá.
- La ventana histórica máxima es de 6 meses.

## 5.5 Hábitos e historial

- La eliminación de hábitos es lógica (`eliminado_en`, `activo=false`).
- Los registros de cumplimiento y las programaciones históricas no se borran.
- La programación es append-only: al editar se cierra la vigente y se crea una nueva.
- Un registro por hábito y fecha; desmarcar actualiza `cumplido=false` sin borrar la fila.

## 5.6 Contrato JSON

- JSON en `snake_case`: `access_token`, `refresh_token`, `nombre_completo`.
- Errores: `{code, message, details, timestamp, path}`.
- No exponer entidades JPA directamente; usar DTOs.
- Fechas en ISO-8601; fechas de negocio con offset de Bogotá cuando aplique.

# 6. Cómo implementar un módulo paso a paso

## 6.1 Antes de codificar

1. Leer `spec.md`, `plan.md`, `research.md`, `data-model.md`, `contracts/` y `tasks.md`.
2. Identificar reglas críticas: validaciones, propiedad, duplicados, límites y fechas.
3. Revisar qué existe en `common/` para no reinventarlo.
4. Crear la rama:

```bash
git checkout main
git pull origin main
git checkout -b feat/002-habitos-crud
```

## 6.2 Pruebas primero

Escribir pruebas para las reglas que no pueden fallar:

- Validaciones y mensajes exactos.
- Autorización por dueño y por rol.
- Duplicados e idempotencia.
- Límites diarios y ventanas de fecha.
- Migraciones y persistencia.

## 6.3 Backend

1. Migración nueva si hay cambios de esquema.
2. Entidad o documento + repositorio.
3. DTOs de request/response con validaciones.
4. Servicio con reglas de negocio y transacciones.
5. Controlador con rutas del contrato.
6. Seguridad: `@AuthenticationPrincipal UsuarioPrincipal` y roles.
7. Anotaciones OpenAPI para endpoints públicos o protegidos.

## 6.4 Frontend

1. Servicio en `src/services/api.js` con el endpoint correspondiente.
2. Página del módulo en `src/pages/<modulo>/`.
3. Mensajes literales del contrato; no inventar textos.
4. Estados de carga, vacío y error.
5. Responsive en 360 px, 768 px y 1280 px.
6. Pruebas Vitest + React Testing Library para lógica de página.

## 6.5 Verificación antes del PR

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
mvn -f backend/pom.xml test
mvn -f backend/pom.xml -DskipTests package
```

Además:

- Probar el flujo en Swagger o con `curl`.
- Verificar que no haya secretos en el diff.
- Revisar que los mensajes coincidan literalmente.
- Confirmar que la migración corre desde cero.

# 7. Convenciones de backend

## 7.1 Paquetes

| Paquete | Responsabilidad |
|---------|-----------------|
| `controller` | HTTP, validación de entrada, códigos de estado |
| `service` | Reglas de negocio y transacciones |
| `repository` | Acceso a datos |
| `entity` | Tablas JPA |
| `document` | Documentos MongoDB |
| `dto` | Request/response; nunca exponer entidades |

## 7.2 Errores

Extender `ApiException` y usar `ErrorResponse`:

```java
throw new ConflictException("HABITO_DUPLICADO", "Ya tienes un hábito con ese nombre.");
```

Códigos HTTP del proyecto:

| Código | Uso |
|--------|-----|
| 200 | consulta o actualización |
| 201 | creación |
| 202 | recuperación solicitada |
| 204 | logout o eliminación |
| 400 | validación de negocio |
| 401 | no autenticado o credenciales inválidas |
| 403 | rol insuficiente |
| 404 | inexistente o de otro usuario |
| 409 | duplicado |
| 429 | bloqueo o límite |
| 503 | Mongo o servicio externo no disponible |

## 7.3 Transacciones

- Las reglas que modifican varias tablas van en `@Transactional` en el servicio.
- Cuidado con excepciones que hacen rollback de auditoría o intentos fallidos.
- Si un efecto debe persistir aunque falle la operación principal, usar una transacción
  separada o `noRollbackFor` según el caso.
- No abrir transacciones en controladores.

## 7.4 Seguridad

- `SecurityConfig` protege todo por defecto.
- Solo son públicos: auth, Swagger, health e info.
- `/api/v1/admin/**` requiere rol administrador.
- El filtro JWT carga el usuario y valida estado/bloqueo.
- No confiar en datos de identidad enviados por el cliente.

## 7.5 Persistencia

- Nombres de columnas en `snake_case`.
- Auditoría con `@CreationTimestamp` y `@UpdateTimestamp`.
- Índices para consultas por dueño, estado y fecha.
- En MongoDB, definir índices en `MongoIndexConfig` o en el documento.
- Si Mongo no está disponible, contenidos responde `503`; el resto del MVP sigue operativo.

## 7.6 Logs

- No incluir PII, contraseñas, tokens ni claves push.
- Preferir mensajes con identificadores internos, no correos ni nombres.
- Los errores no controlados se registran con stack trace, pero sin datos sensibles.

# 8. Convenciones de frontend

En `frontend/`:

- React 18 + Vite 5 + React Router 6 + Axios.
- `src/services/api.js` centraliza la URL base `/api/v1` y los interceptores.
- `src/services/push.js` centraliza permiso, service worker y suscripción push.
- `AuthContext` guarda tokens, programa refresh y cierra sesión tras 30 minutos de
  inactividad.
- Guardas de ruta para estudiante y administrador.
- Mensajes visibles copiados del contrato; no duplicar textos en varios componentes.
- Manejar `401` con refresh y, si falla, logout.
- El service worker vive en `public/sw.js` y se registra desde `src/services/push.js`.
- Accesibilidad: labels, foco, contraste y navegación por teclado.
- Pruebas de lógica con Vitest + React Testing Library.

# 9. Git, commits y pull requests

## 9.1 Convención de commits

Todos los commits siguen **Conventional Commits v1.0.0** y se escriben en **español**.

```text
<tipo>(<alcance>): <descripción>
```

Tipos: `feat`, `fix`, `docs`, `style`, `refactor`, `perf`, `test`, `build`, `ci`, `chore`,
`revert`.

Ejemplos:

```text
feat(habitos): agregar creacion de habitos
fix(auth): corregir bloqueo tras cinco intentos
docs(specs): actualizar contrato de recordatorios
test(usuario): cubrir recuperacion de contrasena
chore(infra): actualizar docker compose
```

Reglas:

- Descripción en imperativo, minúscula y sin punto final.
- Máximo 100 caracteres en la primera línea.
- Cambio incompatible: `!` y footer `BREAKING CHANGE:`.
- El hook `.githooks/commit-msg` rechaza mensajes inválidos.

La guía completa está en `CONTRIBUTING.md`.

## 9.2 Ramas

```text
feat/<modulo>-<tema>
fix/<modulo>-<tema>
docs/<tema>
test/<modulo>-<tema>
chore/<tema>
```

Ejemplos: `feat/004-recordatorios-push`, `fix/002-habito-duplicado`,
`docs/guia-equipo`.

## 9.3 Pull request

Un PR debe incluir:

- Qué cambia y por qué.
- Specs y requisitos afectados.
- Endpoints o pantallas modificadas.
- Pruebas ejecutadas y resultado.
- Migraciones nuevas, si existen.
- Riesgos o decisiones pendientes.
- Checklist de la sección 12.

Reglas:

- PR pequeño y enfocado; no mezclar módulos no relacionados.
- Al menos una revisión antes de merge.
- Cambios en `common/` o migraciones requieren revisión adicional.
- Resolver conversaciones antes de merge.
- Estrategia recomendada: **Squash and merge** con título en Conventional Commits.
- No hacer force-push a `main` ni a ramas compartidas.

## 9.4 Sincronización

```bash
git fetch origin
git rebase origin/main
```

Si hay conflictos, resolverlos localmente, ejecutar pruebas y continuar el rebase. No
commitear archivos generados ni `.env`.

# 10. Base de datos y migraciones

## 10.1 Responsabilidades

| Motor | Uso |
|-------|-----|
| MySQL 8 | usuarios, hábitos, registros, recordatorios, notificaciones, favoritos |
| MongoDB 7 | microcontenidos |
| H2 | desarrollo y pruebas con `MODE=MySQL` |

## 10.2 Migraciones existentes

- `V1__schema.sql`: esquema base de 11 tablas.
- `V2__auth_refresh_and_habits.sql`: refresh tokens, normalización de hábitos, campos de
  recordatorios/notificaciones, suscripciones y favoritos.

## 10.3 Nueva migración

```sql
-- V3__<modulo>_<descripcion>.sql
-- Forward-only. Compatible con MySQL 8 y H2 MODE=MySQL.
```

Checklist:

- Se aplica desde una base vacía.
- No modifica migraciones anteriores.
- No elimina datos sin estrategia.
- Tiene índices y constraints necesarios.
- Pasa `mvn test`.
- El número fue coordinado con el equipo.

## 10.4 Datos semilla

- El administrador de desarrollo se crea con `DevAdminSeeder`.
- Los microcontenidos se cargan con un script de aplicación, no con Flyway.
- No incluir datos personales reales en seeds.

# 11. Pruebas y calidad

## 11.1 Pirámide

| Nivel | Herramienta | Qué cubre |
|-------|-------------|-----------|
| Unitario | JUnit 5 | Reglas de negocio y cálculos |
| Web | MockMvc | Códigos, mensajes, validación y seguridad |
| Integración | Spring Boot Test + H2 | Persistencia, transacciones y migraciones |
| E2E | Navegador/API | Flujos entre módulos |

## 11.2 Mínimo por módulo

| Módulo | Pruebas mínimas |
|--------|-----------------|
| Usuario | registro, duplicado, validación, login, bloqueo, refresh, recuperación |
| Hábitos | CRUD, duplicado, toggle, historial, soft delete, propiedad |
| Recordatorios | CRUD, preferencias, límite, omisiones, push, propiedad |
| Contenidos | filtro, búsqueda, paginación, ocultos, Mongo caído |

## 11.3 Configuración de pruebas

- H2 en memoria con `MODE=MySQL`.
- Mongo deshabilitado en tests.
- `Clock` fijo cuando se prueban fechas o límites.
- No usar datos reales ni servicios externos.
- Los mensajes exactos se validan con `jsonPath`.

## 11.4 Comandos

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
mvn -f backend/pom.xml test
mvn -f backend/pom.xml -DskipTests package
```

# 12. Definición de terminado

Un módulo está terminado cuando:

- [ ] La spec, el contrato y los mensajes están actualizados.
- [ ] Las reglas críticas tienen pruebas automatizadas.
- [ ] `mvn test` pasa sin fallos.
- [ ] La migración corre desde una base limpia.
- [ ] El flujo se verificó en Swagger o en la interfaz.
- [ ] No hay secretos, PII ni tokens en logs o commits.
- [ ] Los mensajes visibles coinciden literalmente con CU/HU.
- [ ] La autorización por dueño y por rol está probada.
- [ ] El PR fue revisado y aprobado.
- [ ] El commit sigue Conventional Commits y está en español.

# 13. Errores comunes y preguntas frecuentes

### Maven usa Java 26 y falla

Exportar JDK 17 antes de compilar:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
```

### Flyway falla por checksum

No editar una migración ya aplicada. Crear una migración nueva y probar desde una base
limpia.

### La migración funciona en H2 pero no en MySQL

Evitar SQL específico de un motor. Probar con MySQL del Compose antes de mergear.

### Recibo 401 después de login

Verificar:

- Header `Authorization: Bearer <access_token>`.
- Token no vencido (30 minutos).
- Usuario activo y no bloqueado.
- Reloj y zona horaria correctos.

### Recibo 403 en vez de 404

Un recurso de otro usuario debe responder `404`. `403` se reserva para rol insuficiente.

### Mongo está caído y todo falla

Solo contenidos debe responder `503`. Login, hábitos y recordatorios deben seguir
funcionando. Revisar que no se esté llamando a Mongo fuera del módulo de contenidos.

### Los tests fallan por Mongo

En tests, Mongo debe estar excluido por configuración. No levantar Mongo para correr
`mvn test`.

### El JSON sale en camelCase

El contrato usa `snake_case`. Revisar `spring.jackson.property-naming-strategy` y las
anotaciones `@JsonProperty` de los DTOs.

### El intento fallido no se guarda

Puede ser un rollback de transacción. Los intentos de login deben persistir aunque la
operación lance una excepción; usar una transacción separada o `noRollbackFor`.

### El nombre de hábito se duplica en concurrencia

MySQL no tiene índice único parcial para hábitos no eliminados. Validar dentro de la
transacción y manejar el conflicto; agregar prueba de concurrencia si aplica.

### Las fechas cambian de día

Usar el bean `Clock` con `America/Bogota`. No usar la zona del servidor ni UTC para fechas
de negocio.

### El hook rechaza mi commit

Leer el mensaje: falta tipo, alcance inválido, descripción vacía, punto final o longitud.
Ejemplo válido: `fix(auth): corregir bloqueo tras cinco intentos`.

# 14. Referencias

| Documento | Uso |
|-----------|-----|
| `specs/README.md` | Índice y convenciones de specs |
| `specs/000-producto/` | Visión, arquitectura y contrato global |
| `specs/009-integracion-mvp/` | MVP, fases, integración y conflictos |
| `specs/001-gestion-usuario/` | Módulo Usuario |
| `specs/002-gestion-habitos/` | Módulo Hábitos |
| `specs/004-recordatorios-notificaciones/` | Módulo Recordatorios |
| `specs/005-contenidos-educativos/` | Módulo Contenidos |
| `CONTRIBUTING.md` | Convención completa de commits |
| `AGENTS.md` | Reglas para agentes y asistentes |
| `infra/docker-compose.yml` | MySQL 8 y MongoDB 7 |
| `.env.example` | Variables de entorno |
| `http://localhost:8080/swagger-ui.html` | Contrato interactivo |

---

**Recordatorio final:** si una regla no está en la spec, no se inventa. Se propone, se
discute, se documenta y recién después se implementa.
