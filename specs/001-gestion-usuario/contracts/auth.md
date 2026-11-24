# Contratos: Autenticación y Usuario

Base `/api/v1` según convenciones globales de `../../000-producto/contracts/api.md`. Detalle canónico del módulo: este archivo.

## POST `/auth/register` (público)

```json
{"nombre_completo":"Ana Pérez","email":" Ana@Correo.com ","password":"Secreta123","confirmacion":"Secreta123"}
```

`201` → `{id,nombre_completo,email,rol,access_token,refresh_token,expires_in:1800}`.

| Caso | Código | code | message |
|------|--------|------|---------|
| Campo vacío | 400 | `CAMPO_OBLIGATORIO` | "Este campo es obligatorio." |
| Correo inválido | 400 | `EMAIL_INVALIDO` | "Ingresa un correo electrónico válido." |
| Contraseña débil | 400 | `PASSWORD_DEBIL` | mensaje de complejidad de RF1 |
| Confirmación distinta | 400 | `PASSWORD_NO_COINCIDE` | "Las contraseñas no coinciden" |
| Correo existente | 409 | `EMAIL_YA_EXISTE` | "Este correo ya tiene una cuenta registrada." |
| Error interno | 500 | `REGISTRO_FALLIDO` | "No pudimos completar el registro. Intenta nuevamente." |

El segundo request de un doble envío usa la misma `409 EMAIL_YA_EXISTE` y no emite tokens.

## POST `/auth/login` (público)

`200` → tokens y datos del usuario.

| Caso | Código | code | message |
|------|--------|------|---------|
| Campos vacíos | 400 | `CAMPOS_REQUERIDOS` | "Complete todos los campos." |
| Correo inválido | 400 | `EMAIL_INVALIDO` | "Ingrese un correo electrónico válido." |
| Credenciales | 401 | `CREDENCIALES_INVALIDAS` | "Usuario o contraseña inválidos." |
| 5 fallos | 429 | `CUENTA_BLOQUEADA` | "Demasiados intentos fallidos. Intente de nuevo en 15 minutos." |
| Servicio caído | 503 | `AUTH_NO_DISPONIBLE` | "No se pudo conectar con el servidor. Intente de nuevo más tarde." |

`429` incluye `bloqueado_hasta`.

## POST `/auth/refresh`

`200` → `{access_token,refresh_token,expires_in:1800}`; rota y revoca el anterior.
`401 TOKEN_INVALIDO` si expiró, fue revocado o no existe.

## POST `/auth/logout`

`204`; revoca el refresh presentado.

## POST `/auth/forgot-password` (público)

`202` → "Te enviamos un enlace a tu correo para restablecer tu contraseña."
`404` → "No encontramos una cuenta con ese correo". `400` si el correo es inválido.
`429 RATE_LIMIT_EXCEDIDO` → "Demasiadas solicitudes. Intenta nuevamente más tarde." con
`Retry-After` al superar 5 solicitudes/IP/hora o 3 por correo/hora. Logs con hash de IP/correo
y alerta al exceder el umbral.

## POST `/auth/reset-password` (público)

`204`; mensaje de éxito "Contraseña actualizada correctamente."
`400 TOKEN_EXPIRADO` → "Este enlace ha expirado. Solicita uno nuevo."

## GET `/usuarios/me`

`200` → `{id,nombre_completo,email,rol,estado}`.
