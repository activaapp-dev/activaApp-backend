# Data Model: Gestión de Usuario

Delta del módulo sobre el modelo global de `../000-producto/data-model.md`.

## `usuarios`

| Campo | Tipo | Regla |
|-------|------|-------|
| id | BIGINT PK | auto |
| nombre_completo | VARCHAR(150) | obligatorio, `trim` |
| email | VARCHAR(255) | obligatorio, único, normalizado, ≤254 |
| password_hash | VARCHAR(255) | BCrypt |
| rol | VARCHAR(20) | `ESTUDIANTE` \| `ADMINISTRADOR` |
| estado | VARCHAR(20) | `ACTIVO` \| `BLOQUEADO` \| `INACTIVO` |
| intentos_fallidos | INT | default 0 |
| bloqueado_hasta | TIMESTAMP | null si no bloqueado |
| created_at / updated_at | TIMESTAMP | auditoría |

Índice único `email`. La normalización se hace en aplicación antes de persistir.

## `refresh_tokens` (V2)

| Campo | Tipo | Regla |
|-------|------|-------|
| id | BIGINT PK | auto |
| usuario_id | BIGINT FK | CASCADE |
| token_hash | VARCHAR(128) | único |
| expira_en | TIMESTAMP | 7 días configurable |
| revocado | BOOLEAN | default false |
| created_at | TIMESTAMP | auditoría |

Rotación: al usar un refresh se revoca y se emite otro. Logout revoca el presentado.

## `password_reset_tokens`

| Campo | Tipo | Regla |
|-------|------|-------|
| id | BIGINT PK | auto |
| usuario_id | BIGINT FK | CASCADE |
| token_hash | VARCHAR(128) | único |
| expira_en | TIMESTAMP | now + 30 min |
| usado | BOOLEAN | default false |
| created_at | TIMESTAMP | auditoría |

Al emitir uno nuevo se invalidan los anteriores. Un token usado o expirado no se reutiliza.

## Invariantes

1. `email` se guarda en minúsculas y sin espacios.
2. Un usuario con `estado != ACTIVO` no puede iniciar sesión.
3. `bloqueado_hasta` en el pasado equivale a no bloqueado y reinicia el contador.
4. Nunca se guarda un token en claro ni se registra en logs.
