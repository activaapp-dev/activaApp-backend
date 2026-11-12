# Data Model: Módulos Usuario, Hábitos, Recordatorios y Contenidos

**Base**: `backend/src/main/resources/db/migration/V1__schema.sql` (MySQL 8 / H2 MySQL) +
MongoDB 7. Las migraciones son forward-only: los cambios de este plan van en `V2__...` y
sucesivas.

## MySQL (núcleo transaccional)

### `usuarios` (existente)

| Campo | Tipo | Regla |
|-------|------|-------|
| id | BIGINT PK | auto |
| nombre_completo | VARCHAR(150) | obligatorio, `trim` |
| email | VARCHAR(255) | obligatorio, único, normalizado `trim+lower`, ≤254 |
| password_hash | VARCHAR(255) | BCrypt |
| rol | VARCHAR(20) | `ESTUDIANTE` \| `ADMINISTRADOR` |
| estado | VARCHAR(20) | `ACTIVO` \| `BLOQUEADO` \| `INACTIVO` |
| intentos_fallidos | INT | default 0 |
| bloqueado_hasta | TIMESTAMP | null si no bloqueado |
| created_at / updated_at | TIMESTAMP | auditoría |

Reglas: unicidad case-insensitive garantizada por normalización previa; 5 fallos
consecutivos → `bloqueado_hasta = now + 15 min`; reset del contador al éxito o al expirar.

### `password_reset_tokens` (existente)

`usuario_id`, `token_hash` único, `expira_en` (30 min), `usado` (un solo uso). Al usarse o
expirar no se reutiliza. Se invalidan los tokens previos al emitir uno nuevo.

### `refresh_tokens` (nuevo, V2)

| Campo | Tipo | Regla |
|-------|------|-------|
| id | BIGINT PK | auto |
| usuario_id | BIGINT FK | ON DELETE CASCADE |
| token_hash | VARCHAR(128) | único |
| expira_en | TIMESTAMP | 7 días deslizantes (configurable) |
| revocado | BOOLEAN | default false |
| created_at | TIMESTAMP | auditoría |

Rotación: cada refresh emite un token nuevo y revoca el anterior. Logout revoca el token
presentado. Nunca se almacena el token en claro.

### `habitos` (existente + V2)

| Campo | Tipo | Regla |
|-------|------|-------|
| id | BIGINT PK | auto |
| usuario_id | BIGINT FK | dueño |
| nombre | VARCHAR(120) | obligatorio, `trim` |
| nombre_normalizado | VARCHAR(120) | nuevo en V2; `lower(trim(nombre))` |
| categoria | VARCHAR(30) | `ALIMENTACION` \| `ACTIVIDAD_FISICA` \| `DESCANSO` \| `ESTUDIO` |
| frecuencia | VARCHAR(20) | `DIARIA` \| `SEMANAL` |
| dias_semana | VARCHAR(20) | ISO 1–7 separados por coma; obligatorio si `SEMANAL` |
| duracion_dias | INT | > 0 |
| activo | BOOLEAN | true mientras no se elimine |
| eliminado_en | TIMESTAMP | soft delete |
| created_at / updated_at | TIMESTAMP | auditoría |

Índice `(usuario_id, activo, eliminado_en)` y `(usuario_id, nombre_normalizado)`.
La unicidad de nombre por usuario se valida en servicio dentro de la transacción, sobre
hábitos no eliminados (MySQL no soporta índice único parcial).

### `habito_programaciones` (existente, append-only)

`habito_id`, `frecuencia`, `dias_semana`, `vigente_desde`, `vigente_hasta`. Al editar se
cierra la programación vigente (`vigente_hasta = hoy - 1`) y se inserta una nueva desde hoy.
Nunca se actualiza el pasado ni se recalculan porcentajes.

### `registros_habito` (existente)

`habito_id`, `usuario_id`, `fecha`, `cumplido`, `registrado_en`. Único `(habito_id, fecha)`.
Upsert por hábito+fecha; desmarcar actualiza `cumplido=false` sin borrar la fila. Índice
`(usuario_id, fecha)` para estadísticas e historial.

### `recordatorios` (existente + V2)

| Campo | Tipo | Regla |
|-------|------|-------|
| id | BIGINT PK | auto |
| habito_id | BIGINT FK | dueño del hábito |
| usuario_id | BIGINT FK | redundante para consultas y seguridad |
| mensaje | VARCHAR(140) | nuevo en V2; obligatorio |
| hora | TIME | `HH:MM` |
| dias_semana | VARCHAR(20) | ISO 1–7 |
| activo | BOOLEAN | activar/desactivar sin eliminar |
| created_at / updated_at | TIMESTAMP | auditoría |

Al eliminar lógicamente un hábito, sus recordatorios se marcan inactivos y se excluyen del
envío (A-1). No se crean recordatorios para hábitos eliminados.

### `preferencias_notificacion` (existente + V2)

`usuario_id` único, `notificaciones_activas` (global), `limite_diario` (1–5, default 5),
`updated_at`. El cambio aplica de inmediato; el conteo se reinicia a las 00:00 de
America/Bogota. Se crea de forma perezosa con defaults al primer acceso.

### `notificaciones_enviadas` (existente + V2)

| Campo | Tipo | Regla |
|-------|------|-------|
| id | BIGINT PK | auto |
| usuario_id | BIGINT FK | destinatario |
| recordatorio_id | BIGINT FK | ON DELETE SET NULL |
| tipo | VARCHAR(30) | `RECORDATORIO` \| `RACHA` \| ... |
| estado | VARCHAR(20) | nuevo: `ENVIADA` \| `OMITIDA` \| `ERROR` |
| motivo | VARCHAR(40) | nuevo: `LIMITE`, `SIN_PERMISO`, `GLOBAL_OFF`, `HABITO_OFF`, `SIN_SUSCRIPCION`, `ERROR_PUSH` |
| enviada_en | TIMESTAMP | fecha/hora Bogotá |
| detalle | VARCHAR(255) | sin PII |

Índice `(usuario_id, enviada_en)`; el conteo diario filtra `estado='ENVIADA'`.

### `push_subscriptions` (existente + V2)

`usuario_id`, `endpoint` (único), `p256dh`, `auth`, `created_at`, `updated_at`,
`activa`. Varias suscripciones por usuario (varios navegadores); se desactivan las que
devuelvan 404/410 del servicio push.

### `favoritos` (nuevo, V2 — RF19 Ideal)

`usuario_id`, `contenido_id` (ObjectId de Mongo como CHAR(24)), `created_at`.
PK compuesta `(usuario_id, contenido_id)` para idempotencia; FK a usuarios con CASCADE.
Índice `(usuario_id, created_at)`.

## MongoDB (microcontenidos)

Colección `microcontenidos`:

```json
{
  "_id": "ObjectId",
  "titulo": "Hidratación durante el estudio",
  "cuerpo": "Texto completo...",
  "resumen": "Primeras 150 palabras o extracto",
  "categoria": "ALIMENTACION",
  "fuente": "OMS",
  "fuente_url": "https://...",
  "tipo": "TIP",
  "visible_estudiantes": true,
  "activo": true,
  "creado_por": "ADMIN",
  "creado_en": "ISODate",
  "actualizado_en": "ISODate"
}
```

- `categoria`: `ALIMENTACION` \| `ACTIVIDAD_FISICA` \| `DESCANSO` \| `ESTUDIO`.
- `tipo`: `TIP` \| `RUTINA` \| `CONSEJO` \| `MOTIVACIONAL`.
- `fuente`: obligatoria para `TIP`, `RUTINA` y `CONSEJO` (RF18, HU-15 CA1).
- Índices: `{activo:1, visible_estudiantes:1, categoria:1, creado_en:-1}` y
  `{activo:1, visible_estudiantes:1, tipo:1, creado_en:-1}`.
- Búsqueda por palabra clave: índice de texto sobre `titulo` y `cuerpo` (o regex
  case-insensitive con límite; se elige texto en implementación).
- Los inactivos/ocultos se excluyen en todas las consultas de estudiante y devuelven 404
  por identificador.
- `resumen` se calcula al publicar (máximo 150 palabras) para que el listado no envíe el
  cuerpo completo.

## Relaciones

```text
usuarios 1─N habitos 1─N habito_programaciones
usuarios 1─N habitos 1─N registros_habito
usuarios 1─N recordatorios N─1 habitos
usuarios 1─1 preferencias_notificacion
usuarios 1─N notificaciones_enviadas N─1 recordatorios
usuarios 1─N push_subscriptions
usuarios 1─N favoritos N─1 microcontenidos (referencia lógica)
usuarios 1─N refresh_tokens
usuarios 1─N password_reset_tokens
```

## Reglas de integridad

1. Ningún endpoint acepta `usuario_id` del cliente; se toma del JWT.
2. Todo acceso a hábito/recordatorio valida propiedad; si no, 404.
3. `registros_habito` no se borra al editar ni al eliminar lógicamente el hábito.
4. `notificaciones_enviadas` es append-only; el límite se calcula por fecha Bogotá.
5. Las contraseñas y tokens se almacenan hasheados; los logs no incluyen PII ni claves push.
6. Las fechas de negocio (`fecha` de registro, conteo diario, ventana de 6 meses) usan
   America/Bogota.

## Migraciones previstas

- `V2__auth_refresh_and_habits.sql`: `refresh_tokens`, `habitos.nombre_normalizado`,
  índices, `recordatorios.mensaje`, `recordatorios.updated_at`,
  `preferencias_notificacion.updated_at`, `notificaciones_enviadas.estado/motivo`,
  `push_subscriptions.updated_at/activa`, `favoritos`.
- Datos semilla de microcontenidos vía script de aplicación (no Flyway, por ser Mongo).
