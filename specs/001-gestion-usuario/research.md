# Research: Gestión de Usuario

## Decisiones

### D1. Refresh token rotativo

**Decisión**: access JWT de 30 min + refresh token opaco hasheado en MySQL, rotado en cada
uso y revocado en logout. Duración 7 días deslizantes (configurable).

**Razón**: RNF7 exige refresh; CU02 lo menciona. Guardar solo el hash evita robo desde la
base. La rotación detecta reutilización.

**Alternativa descartada**: sesión solo con access token (incumple RNF7); refresh en cookie
sin almacenamiento (no permite revocación central).

### D2. Recuperación revela si el correo existe

**Decisión**: seguir HU-03/CU03: si no existe, responder "No encontramos una cuenta con ese
correo".

**Razón**: es un criterio de aceptación explícito de Notion (A-5). Se mitiga con rate limit
y monitoreo; se documenta el riesgo de enumeración.

**Alternativa descartada**: respuesta genérica del spec anterior (contradice HU-03).

### D3. Normalización de correo

**Decisión**: `trim` + minúsculas antes de validar y guardar; unicidad case-insensitive.

**Razón**: RF1 y HU-01 CA2. Evita duplicados por mayúsculas o espacios.

### D4. Bloqueo de cuenta

**Decisión**: contador de fallos consecutivos; al quinto, `bloqueado_hasta = now + 15 min`;
reset al éxito o al expirar. Mensaje exacto de HU-02.

**Razón**: RF2 y HU-02 CA7. El estado se calcula en servidor, no en cliente.

### D5. Inactividad

**Decisión**: el frontend cierra sesión tras 30 min sin actividad y el backend expira el
access token a los 30 min; el refresh no revive una sesión inactiva cerrada.

**Razón**: RNF22 y HU-02 CA6.

### D6. Correo de recuperación

**Decisión**: token aleatorio de un solo uso, hash SHA-256, vigencia 30 min. SMTP en
producción; en dev se registra en log con bandera.

**Razón**: RF3 y CU03; permite probar sin proveedor externo.

## Conflictos

| ID | Conflicto | Tratamiento |
|----|-----------|-------------|
| A-5 | Spec previo no revelaba existencia del correo; HU-03 sí | Prevalece HU-03 |
| A-6 | Duración del refresh no especificada | 7 días configurable |
| — | CU02 menciona refresh; plan maestro anterior lo difería | Se incluye por RNF7 |

## Riesgos

- Fuerza bruta distribuida: añadir rate limit por IP/correo además del bloqueo por cuenta.
- SMTP no configurado: el arranque en producción debe fallar si faltan variables.
- Tokens en logs: prohibido; solo el token de desarrollo bajo bandera explícita.
