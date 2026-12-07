# Data Model: ActivaApp MVP

**Feature**: `000-producto` | **Motor**: MySQL 8.0 (core) + MongoDB 7 (contenidos)

## Convenciones

- IDs numéricos `BIGINT AUTO_INCREMENT` en MySQL; `String` ObjectId en MongoDB.
- Fechas de negocio en `DATE`; marcas técnicas en `TIMESTAMP`.
- Enums persistidos como `VARCHAR` (compatibilidad H2/MySQL y evolución controlada).
- Borrado lógico en hábitos (`eliminado_en`) para conservar historial (RF6/RF7).
- `dias_semana` se guarda como CSV ISO (`1`=lunes … `7`=domingo), p. ej. `1,3,5`.

## MySQL — Núcleo transaccional

### usuarios

| Columna | Tipo | Reglas |
|---------|------|--------|
| id | BIGINT PK | auto |
| nombre_completo | VARCHAR(150) | obligatorio |
| email | VARCHAR(255) | UNIQUE, normalizado lower |
| password_hash | VARCHAR(255) | BCrypt |
| rol | VARCHAR(20) | ESTUDIANTE / ADMINISTRADOR |
| estado | VARCHAR(20) | ACTIVO / INACTIVO / ELIMINADO |
| intentos_fallidos | INT | default 0 (RF2) |
| bloqueado_hasta | TIMESTAMP NULL | bloqueo 15 min |
| created_at / updated_at | TIMESTAMP | auditoría |

Índice: `uq_usuarios_email (email)` con collation `utf8mb4_unicode_ci` (case-insensitive).

### password_reset_tokens

| Columna | Tipo | Reglas |
|---------|------|--------|
| id | BIGINT PK | |
| usuario_id | BIGINT FK usuarios | ON DELETE CASCADE |
| token_hash | VARCHAR(128) | SHA-256 del token, UNIQUE |
| expira_en | TIMESTAMP | vigencia corta (30 min) |
| usado | BOOLEAN | default false |
| created_at | TIMESTAMP | |

### habitos

| Columna | Tipo | Reglas |
|---------|------|--------|
| id | BIGINT PK | |
| usuario_id | BIGINT FK usuarios | dueño |
| nombre | VARCHAR(120) | obligatorio |
| categoria | VARCHAR(30) | ALIMENTACION / ACTIVIDAD_FISICA / DESCANSO / ESTUDIO |
| frecuencia | VARCHAR(20) | DIARIA / SEMANAL |
| dias_semana | VARCHAR(20) NULL | CSV ISO ordenado para SEMANAL; vacío en DIARIA |
| duracion_dias | INT NULL | duración objetivo |
| activo | BOOLEAN | default true |
| created_at / updated_at | TIMESTAMP | |
| eliminado_en | TIMESTAMP NULL | soft delete |

Índice: `idx_habitos_usuario (usuario_id, activo)`.

### habito_programaciones (append-only)

| Columna | Tipo | Reglas |
|---------|------|--------|
| id | BIGINT PK | |
| habito_id | BIGINT FK habitos | ON DELETE RESTRICT (V5) |
| frecuencia | VARCHAR(20) | versión vigente |
| dias_semana | VARCHAR(20) NULL | versión vigente |
| vigente_desde | DATE | inicio de la versión |
| vigente_hasta | DATE NULL | null = versión actual |

Regla: al editar frecuencia se cierra la versión anterior (`vigente_hasta = hoy`) y se
inserta una nueva con `vigente_desde = hoy`. Nunca se actualizan registros pasados (RF6/RF7).

### registros_habito

| Columna | Tipo | Reglas |
|---------|------|--------|
| id | BIGINT PK | |
| habito_id | BIGINT FK habitos | |
| usuario_id | BIGINT FK usuarios | |
| fecha | DATE | día de negocio (Bogotá) |
| cumplido | BOOLEAN | default true |
| registrado_en | TIMESTAMP | |

Índice UNIQUE: `uq_registro_habito_fecha (habito_id, fecha)` → idempotencia (RF5).

### recordatorios

| Columna | Tipo | Reglas |
|---------|------|--------|
| id | BIGINT PK | |
| habito_id | BIGINT FK habitos | |
| usuario_id | BIGINT FK usuarios | |
| hora | TIME | hora local |
| dias_semana | VARCHAR(20) | CSV ISO |
| activo | BOOLEAN | default true |
| created_at | TIMESTAMP | |

### preferencias_notificacion

| Columna | Tipo | Reglas |
|---------|------|--------|
| id | BIGINT PK | |
| usuario_id | BIGINT FK UNIQUE | 1:1 con usuario |
| notificaciones_activas | BOOLEAN | default true (RF15) |
| limite_diario | INT | default 5, rango 0–5 (RF16) |

### notificaciones_enviadas

| Columna | Tipo | Reglas |
|---------|------|--------|
| id | BIGINT PK | |
| usuario_id | BIGINT FK | |
| recordatorio_id | BIGINT FK NULL | |
| tipo | VARCHAR(30) | RECORDATORIO / RACHA_RIESGO / MOTIVACIONAL |
| enviada_en | TIMESTAMP | |
| detalle | VARCHAR(255) | texto corto, sin PII |

Índice: `idx_notif_usuario_fecha (usuario_id, enviada_en)` para el límite diario.

### push_subscriptions

| Columna | Tipo | Reglas |
|---------|------|--------|
| id | BIGINT PK | |
| usuario_id | BIGINT FK | |
| endpoint | VARCHAR(500) | URL del servicio push |
| p256dh | VARCHAR(255) | clave pública |
| auth | VARCHAR(255) | secreto |
| created_at | TIMESTAMP | |

### periodos_academicos

| Columna | Tipo | Reglas |
|---------|------|--------|
| id | BIGINT PK | |
| usuario_id | BIGINT FK | calendario personal |
| titulo | VARCHAR(120) | p. ej. "Parciales" |
| tipo | VARCHAR(20) | EVALUACION / ENTREGA / OTRO |
| fecha_inicio | DATE | inclusive |
| fecha_fin | DATE | inclusive |
| created_at | TIMESTAMP | |

Índice: `idx_periodos_usuario (usuario_id, fecha_inicio, fecha_fin)`.

### rachas

| Columna | Tipo | Reglas |
|---------|------|--------|
| id | BIGINT PK | |
| usuario_id | BIGINT FK UNIQUE | 1:1 |
| dias_consecutivos | INT | default 0 |
| record_historico | INT | default 0 |
| ultima_fecha_cumplimiento | DATE NULL | |
| protegida_hasta | DATE NULL | fin de período de alta carga |
| actualizada_en | TIMESTAMP | |

## MongoDB — `microcontenidos`

```json
{
  "_id": "ObjectId",
  "id_contenido": "string",
  "titulo": "string",
  "cuerpo": "string",
  "tipo": "tip | rutina | frase",
  "categoria_id": "string",
  "categoria_nombre": "string",
  "fuente": "string",
  "activo": true,
  "visible_estudiantes": true,
  "publicado_en": "ISODate",
  "tags": ["string"],
  "url_media": "string | null"
}
```

- `fuente` obligatoria para `tip` y `rutina`; opcional para `frase`.
- `categoria_id` referencia `categorias.id_categoria`; `categoria_nombre` se denormaliza.
- `visible_estudiantes` es independiente de `activo`.
- Sin `resumen`; la vista previa del listado se calcula desde `cuerpo`.
- Límites: `titulo` ≤120 caracteres; `cuerpo` ≤1000 caracteres.
- Índices: `{activo:1,visible_estudiantes:1,categoria_id:1,publicado_en:-1}`,
  `{activo:1,visible_estudiantes:1,tipo:1,publicado_en:-1}`; índice de texto en
  `titulo`/`cuerpo` si se usa `$text`.

## MongoDB — `categorias`

```json
{
  "_id": "ObjectId",
  "id_categoria": "string",
  "nombre": "string",
  "descripcion": "string | null",
  "icono_url": "string | null",
  "orden": 1,
  "activo": true,
  "total_contenidos": 0
}
```

- `id_categoria` es la referencia usada por `microcontenidos.categoria_id`.
- Índice único en `id_categoria`; índice `{activo:1,orden:1}`.

## MySQL — `contenido_visto` (RF19/RF21, opcional)

| Columna | Tipo | Reglas |
|---------|------|--------|
| usuario_id | BIGINT FK usuarios | dueño del registro |
| contenido_id | VARCHAR(24) | ObjectId de Mongo |
| visto_en | TIMESTAMP NULL | RF21; null = no visto |
| favorito | BOOLEAN | default false (RF19) |
| favorito_en | TIMESTAMP NULL | cuándo se marcó favorito |

PK `(usuario_id, contenido_id)`; índices `(usuario_id, visto_en)` y
`(usuario_id, favorito)`. En el MCBD, la tabla es `CONTENIDO_VISTO`; en este repositorio
se implementa como `contenido_visto` con columnas físicas `usuario_id` y `contenido_id`.
La V2 aplicada crea `favoritos`; este diseño se aplica en la migración V6 (no editar V1–V5).

## Derivaciones (no persistidas)

- **Modo académico**: si hoy ∈ [fecha_inicio, fecha_fin] de un período → ALERTA (evaluación
  o entrega en curso); si faltan ≤3 días para el siguiente período → RECUPERACION; en otro
  caso NORMAL. Zona America/Bogota.
- **Racha**: días consecutivos con al menos un registro cumplido, contando desde hoy hacia
  atrás, saltando días dentro de períodos protegidos.
- **Porcentaje semanal**: registros cumplidos / ocurrencias esperadas según programación
  vigente en la semana ISO actual.

## Transiciones de estado

- Hábito: `ACTIVO → eliminado_en != null` (soft delete). Nunca se borra físicamente.
- Usuario: `ACTIVO → INACTIVO → ELIMINADO`; el login solo permite ACTIVO.
- Token de recuperación: `vigente → usado` al cambiar la contraseña; `vigente → expirado`
  por tiempo.
