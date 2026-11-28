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

`usuario_id` único, `notificaciones_activas` (global), `limite_diario` (1–10, default 5),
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

### `contenido_visto` (nuevo, V3 — RF19/RF21 Ideal)

| Campo | Tipo | Regla |
|-------|------|-------|
| usuario_id | BIGINT FK usuarios | dueño del registro |
| contenido_id | VARCHAR(24) | ObjectId de Mongo |
| visto_en | TIMESTAMP NULL | RF21; null = no visto |
| favorito | BOOLEAN | default false (RF19) |
| favorito_en | TIMESTAMP NULL | cuándo se marcó favorito |

PK `(usuario_id, contenido_id)` para idempotencia; índices `(usuario_id, visto_en)` y
`(usuario_id, favorito)`. En el MCBD la tabla es `CONTENIDO_VISTO` y usa
`idUsuario`/`id_contenido`; el tipo de `usuario_id` debe coincidir con `usuarios.id`
(BIGINT). La V2 aplicada crea `favoritos`; la V3 debe crear o evolucionar esta tabla sin
editar V1/V2.

## MongoDB (microcontenidos y categorias)

### `microcontenidos`

```json
{
  "_id": "ObjectId",
  "id_contenido": "string",
  "titulo": "Hidratación durante el estudio",
  "cuerpo": "Texto completo...",
  "tipo": "tip",
  "categoria_id": "alimentacion",
  "categoria_nombre": "Alimentación",
  "fuente": "OMS",
  "activo": true,
  "visible_estudiantes": true,
  "publicado_en": "ISODate",
  "tags": ["hidratación", "agua"],
  "url_media": null
}
```

- `tipo`: `tip` \| `rutina` \| `frase` (minúsculas, como Notion).
- `fuente`: obligatoria para `tip` y `rutina`; opcional para `frase` (RF18).
- `categoria_id` referencia `categorias.id_categoria`; `categoria_nombre` se denormaliza.
- `visible_estudiantes` es independiente de `activo`.
- Sin `resumen`; la vista previa del listado se calcula desde `cuerpo`.
- Límites: `titulo` ≤120 caracteres; `cuerpo` ≤1000 caracteres.
- Índices: `{activo:1,visible_estudiantes:1,categoria_id:1,publicado_en:-1}`,
  `{activo:1,visible_estudiantes:1,tipo:1,publicado_en:-1}`; índice de texto sobre
  `titulo`/`cuerpo` si se usa `$text`.
- Los inactivos/ocultos se excluyen en todas las consultas de estudiante y devuelven 404
  por identificador.

### `categorias`

```json
{
  "_id": "ObjectId",
  "id_categoria": "alimentacion",
  "nombre": "Alimentación",
  "descripcion": "Contenido sobre alimentación saludable",
  "icono_url": "https://...",
  "orden": 1,
  "activo": true,
  "total_contenidos": 12
}
```

- `id_categoria` es la referencia usada por `microcontenidos.categoria_id`.
- `nombre` se copia a `microcontenidos.categoria_nombre` al publicar/editar.
- Índice único en `id_categoria`; índice `{activo:1,orden:1}`.

## Relaciones

```text
usuarios 1─N habitos 1─N habito_programaciones
usuarios 1─N habitos 1─N registros_habito
usuarios 1─N recordatorios N─1 habitos
usuarios 1─1 preferencias_notificacion
usuarios 1─N notificaciones_enviadas N─1 recordatorios
usuarios 1─N push_subscriptions
usuarios 1─N contenido_visto N─1 microcontenidos (referencia lógica)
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
7. `contenido_id` se valida contra Mongo antes de guardar el visto/favorito; desmarcar
   visto no elimina el favorito y viceversa.
8. Solo se exponen contenidos con `activo=true` y `visible_estudiantes=true`; el detalle
   de uno oculto/inactivo devuelve 404.

## Migraciones previstas

- `V2__auth_refresh_and_habits.sql` (aplicada): `refresh_tokens`, `habitos.nombre_normalizado`,
  índices, `recordatorios.mensaje`, `recordatorios.updated_at`,
  `preferencias_notificacion.updated_at`, `notificaciones_enviadas.estado/motivo`,
  `push_subscriptions.updated_at/activa`, `favoritos`. No editar esta migración.
- `V3__contenido_visto.sql` (prevista): crea/evoluciona `contenido_visto` con
  `visto_en`, `favorito`, `favorito_en`, PK e índices; migra los datos de `favoritos`.
- Datos semilla de `microcontenidos` y `categorias` vía script de aplicación (no Flyway,
  por ser Mongo).
