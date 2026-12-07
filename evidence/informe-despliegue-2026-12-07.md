# Informe de despliegue de bases de datos

**Fecha**: 2026-12-07
**Proyecto**: ActivaApp MVP
**Commit base**: `2de9202` (Merge PR #2 — `005-contenidos-educativos`)
**Responsable**: Equipo ActivaApp

## 1. Resumen

Se desplegaron localmente los dos motores de persistencia del sistema mediante Docker Compose:

- **MySQL 8.0.46** (núcleo transaccional) — contenedor `activaapp-mysql`, puerto `3306`.
- **MongoDB 7.0** (contenidos documentales) — contenedor `activaapp-mongo`, puerto `27017`.

Ambos contenedores arrancaron y alcanzaron el estado `healthy`.

## 2. Estado de los servicios

| Servicio | Imagen | Estado | Puertos |
|---|---|---|---|
| `activaapp-mysql` | `mysql:8.0` | healthy | 3306 → 3306 |
| `activaapp-mongo` | `mongo:7.0` | healthy | 27017 → 27017 |

## 3. MySQL — esquema relacional

Migraciones Flyway aplicadas correctamente (7 de 7):

| Versión | Descripción | Estado |
|---|---|---|
| 1 | schema | OK |
| 2 | auth refresh and habits | OK |
| 3 | habits fk restrict | OK |
| 4 | racha habito fk restrict | OK |
| 5 | habito programaciones fk restrict | OK |
| 6 | recordatorios activo hora | OK |
| 7 | contenido visto | OK |

Tablas creadas (15): `usuarios`, `refresh_tokens`, `password_reset_tokens`, `habitos`,
`habito_programaciones`, `registros_habito`, `recordatorios`, `preferencias_notificacion`,
`notificaciones_enviadas`, `push_subscriptions`, `periodos_academicos`, `rachas`,
`favoritos`, `contenido_visto`, `flyway_schema_history`.

## 4. MongoDB — modelo documental

Colecciones detectadas en la base `activaapp`:

- `microcontenidos` — 6 documentos
- `categorias` — 4 documentos

Seed cargado con `scripts/seed-microcontenidos.js`.

## 5. Verificación del backend

El backend arrancó con perfil `prod` y verificó la conexión a ambos motores:

- Health check: `{"status":"UP"}` en `/actuator/health` (puerto 8081).
- Flyway: `Schema 'activaapp' is up to date` (versión 7).
- MongoDB: `MONGO CONNECTED` (standalone en `localhost:27017`).

## 6. Incidencias detectadas

1. **Conflicto de versión de migración** (corregido): el merge trajo dos archivos `V6`
   (`V6__recordatorios_activo_hora.sql` y `V6__contenido_visto.sql`). Se renombró el
   segundo a `V7__contenido_visto.sql` para respetar la numeración de Flyway.
   Pendiente de commit.

2. **Conflicto de índice MongoDB** (no bloqueante): `MongoIndexConfig` intenta crear un
   índice compuesto que ya existe con otro nombre (definido vía `@CompoundIndexes` en
   `Microcontenido`). Genera un `IndexOptionsConflict` manejado con `try/catch`; no impide
   el arranque. Pendiente de limpiar la duplicación.

3. **Conflicto de índice MongoDB** (no bloqueante, resuelto el seed): la colección
   `microcontenidos` tiene índices duplicados con nombres distintos (`idx_microcontenidos_*`
   de `@CompoundIndexes` y los genéricos de `MongoIndexConfig`). No impide el arranque.

## 7. Pendientes

- [ ] Commit del renombrado `V7__contenido_visto.sql`.
- [ ] Eliminar la duplicación de definición de índices de `microcontenidos`.
