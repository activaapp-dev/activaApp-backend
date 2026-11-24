# Feature Specification: Gestión de Usuario

**Feature Branch**: `001-gestion-usuario` · **Status**: Draft

**Input**: ERS v2.0 §5.1 RF1–RF3 · CU01–CU03 · HU-01–HU-03 (Notion).

## User Scenarios & Testing

### US1 — Registro de estudiante (RF1 / CU01 / HU-01)

**Independent Test**: registro válido crea cuenta, inicia sesión y redirige; duplicado
devuelve 409 con el mensaje exacto sin crear otra cuenta ni otra sesión.

1. **Given** nombre, correo nuevo y contraseña válida con confirmación, **When** registro,
   **Then** 201, sesión iniciada y redirección al panel mostrando el nombre.
2. **Given** un campo obligatorio vacío, **When** registro, **Then** 400 "Este campo es
   obligatorio.".
3. **Given** correo con formato inválido o >254 caracteres, **When** registro, **Then** 400
   "Ingresa un correo electrónico válido.".
4. **Given** contraseña con menos de 8 caracteres o menos de 3 de las 4 categorías, **When**
   registro, **Then** 400 con el mensaje de complejidad.
5. **Given** confirmación distinta, **When** registro, **Then** 400 "Las contraseñas no
   coinciden" y no se crea la cuenta.
6. **Given** correo existente con otra capitalización o espacios, **When** registro, **Then**
   409 "Este correo ya tiene una cuenta registrada.".
7. **Given** doble clic o doble envío, **When** llegan dos solicitudes, **Then** se crea una
   cuenta y una sola sesión: el primer request responde 201 y el segundo 409 "Este correo ya
   tiene una cuenta registrada." sin emitir otro token.
8. **Given** fallo del servidor, **When** registro, **Then** "No pudimos completar el
   registro. Intenta nuevamente.".

### US2 — Inicio de sesión (RF2 / CU02 / HU-02)

1. **Given** credenciales válidas, **When** login, **Then** 200 con access token (30 min) y
   refresh token; redirección al panel con el nombre.
2. **Given** correo inexistente, contraseña errada o ambos, **When** login, **Then** 401
   "Usuario o contraseña inválidos.".
3. **Given** campos vacíos, **When** login, **Then** 400 "Complete todos los campos.".
4. **Given** correo con formato inválido, **When** login, **Then** 400 "Ingrese un correo
   electrónico válido.".
5. **Given** 5 fallos consecutivos, **When** intento de nuevo, **Then** 429 "Demasiados
   intentos fallidos. Intente de nuevo en 15 minutos." con `bloqueado_hasta`; el contador se
   reinicia al éxito o al cumplir los 15 minutos.
6. **Given** sesión activa, **When** pasan 30 minutos de inactividad, **Then** se cierra
   automáticamente (RNF22).
7. **Given** el servicio de autenticación caído, **When** login, **Then** "No se pudo
   conectar con el servidor. Intente de nuevo más tarde.".

### US3 — Recuperación de contraseña (RF3 / CU03 / HU-03)

1. **Given** la pantalla de login, **When** la abro, **Then** existe "¿Olvidaste tu
   contraseña?".
2. **Given** correo registrado, **When** solicito recuperación, **Then** 202 "Te enviamos un
   enlace a tu correo para restablecer tu contraseña." y se envía un enlace de un solo uso
   con vigencia de 30 minutos.
3. **Given** correo no registrado, **When** solicito recuperación, **Then** 404 "No
   encontramos una cuenta con ese correo" (A-5).
4. **Given** token vigente, **When** restablezco, **Then** 204, mensaje "Contraseña
   actualizada correctamente." y redirección al login; el token no se reutiliza.
5. **Given** token expirado o usado, **When** lo reutilizo, **Then** 400 "Este enlace ha
   expirado. Solicita uno nuevo.".
6. **Given** más de 5 solicitudes por IP en una hora o 3 por correo, **When** solicito
   recuperación, **Then** 429 `RATE_LIMIT_EXCEDIDO` con `Retry-After` y mensaje "Demasiadas
   solicitudes. Intenta nuevamente más tarde.".

### Edge Cases

- Correo con espacios/mayúsculas → `trim` + minúsculas antes de validar y guardar.
- Correo >254 → 400.
- Cuenta `INACTIVA` o `BLOQUEADA` → login rechazado con mensaje genérico.
- Refresh token vencido, revocado o reutilizado → 401 y sesión cerrada.
- Logout revoca el refresh presentado; el access token expira en ≤30 min.
- Los logs no contienen contraseñas, tokens ni PII.

## Requirements

- **FR-001**: Registro con nombre (≤150), correo válido normalizado (≤254), contraseña
  (≥8, 3 de 4 categorías) y confirmación obligatoria.
- **FR-002**: Login con mensaje genérico, bloqueo de 15 min tras 5 fallos y reset del
  contador; access JWT de 30 min y refresh rotativo revocable (RNF7).
- **FR-003**: Recuperación con token hasheado de un solo uso y expiración de 30 min; envío
  por SMTP configurable (log en desarrollo).
- **FR-004**: Contraseñas con BCrypt; sesión cerrada tras 30 min de inactividad (RNF22).
- **FR-005**: Unicidad de correo case-insensitive; ante doble envío se crea una sola cuenta
  y el segundo request responde 409 sin emitir otra sesión.

### Key Entities

- **Usuario**: id, nombre_completo, email único normalizado, password_hash, rol, estado,
  intentos_fallidos, bloqueado_hasta.
- **RefreshToken**: usuario, token_hash, expira_en, revocado.
- **PasswordResetToken**: usuario, token_hash, expira_en, usado.

## Success Criteria

- **SC-001**: 100% de RF1–RF3 cubierto por pruebas automatizadas.
- **SC-002**: Los mensajes visibles coinciden literalmente con CU/HU.
- **SC-003**: Ningún log o respuesta expone tokens, hash ni existencia de correo en login.
- **SC-004**: Registro + login <3 s en condiciones normales (RNF11).

## Assumptions & Conflicts

- A-5: HU-03/CU03 exigen revelar cuando el correo no existe; se sigue Notion y se documenta
  el riesgo de enumeración. Mitigación concreta: 5 solicitudes/IP/hora, 3 por correo/hora,
  `429 RATE_LIMIT_EXCEDIDO` con `Retry-After` y monitoreo con hash de IP/correo y alerta.
- A-6: la duración del refresh no está especificada; se adopta 7 días deslizantes,
  configurable y revocable.
- No hay login social, modo invitado ni verificación de correo en el MVP.

## Traceability

Base: `/api/v1`.

| RF | CU | HU | Endpoint |
|----|----|----|----------|
| RF1 | CU01 | HU-01 | POST /auth/register |
| RF2 | CU02 | HU-02 | POST /auth/login, /auth/refresh, /auth/logout |
| RF3 | CU03 | HU-03 | POST /auth/forgot-password, /auth/reset-password |
