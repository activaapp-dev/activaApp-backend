# Implementation Plan: Gestión de Usuario

**Branch**: `001-gestion-usuario` | **Date**: 2026-11-11 | **Spec**: [spec.md](./spec.md)

**Input**: ERS v2.0 RF1–RF3; CU01–CU03; HU-01–HU-03. Convenciones globales en
`../000-producto/contracts/api.md`; detalle del módulo en `contracts/auth.md`.

## Summary

Implementar registro, inicio/cierre de sesión, refresh rotativo y recuperación de contraseña
con mensajes exactos de Notion. La seguridad se apoya en Spring Security, BCrypt, JWT de 30
minutos y refresh token hasheado en MySQL. El frontend usa un `AuthContext` con guardas de
ruta y cierre por inactividad.

## Technical Context

- **Backend**: Java 17, Spring Boot 3.3.5, Spring Security, JJWT 0.12.6, Spring Data JPA,
  Validation, Flyway.
- **Frontend**: React 18, React Router 6, Axios, Context API.
- **Storage**: MySQL `usuarios`, `refresh_tokens`, `password_reset_tokens`.
- **Correo**: SMTP configurable; en desarrollo el token se registra en log si
  `APP_RESET_EXPOSE_TOKEN=true`.
- **Zona horaria**: America/Bogota para bloqueos y expiraciones mostradas.

## Constitution Check

- [x] Spec-first: RF1–RF3 trazados a CU/HU y a endpoints.
- [x] Seguridad: BCrypt, JWT 30 min, refresh rotativo, errores genéricos en login.
- [x] Test-first: registro, bloqueo, refresh y reset con pruebas de contrato.
- [x] Sin PII ni secretos en logs.

## Module Structure

```text
backend/src/main/java/com/activaapp/
├── common/security/{JwtService,SecurityConfig,RefreshTokenService,UserDetailsService}
├── usuario/{controller,service,repository,entity,dto}
└── common/api/{ErrorResponse,ApiExceptionHandler}
frontend/src/pages/auth/{Login,Register,ForgotPassword,ResetPassword}
frontend/src/context/AuthContext.jsx
```

## Design

### Backend

- `Usuario`: id, nombre, email normalizado único, hash, rol, estado, intentos, bloqueo.
- `RefreshToken`: hash, expiración, revocado; rotación en cada refresh.
- `PasswordResetToken`: hash, expiración 30 min, usado.
- `AuthService`: registro idempotente, login con bloqueo, refresh/logout, reset.
- `AuthController`: `/auth/register`, `/auth/login`, `/auth/refresh`, `/auth/logout`,
  `/auth/forgot-password`, `/auth/reset-password`.
- `UsuarioController`: `GET /usuarios/me`.
- Filtro JWT que carga `usuario_id` y `rol`; los controladores nunca reciben el id del
  cliente.

### Frontend

- Formularios con validación y mensajes literales de CU/HU.
- `AuthContext` guarda tokens, programa refresh y cierra sesión tras 30 min de inactividad.
- Guardas de ruta para estudiantes y administradores.

## Phases

1. Tests de contrato: registro, login, bloqueo, refresh, reset.
2. Entidades, repositorios y migración V2.
3. `AuthService` y `RefreshTokenService`.
4. Controladores y seguridad.
5. Páginas y `AuthContext`.
6. Integración con 002 (usuario autenticado) y verificación de mensajes.

## Testing

- Unitarios: normalización de correo, complejidad, bloqueo, rotación y reutilización.
- MockMvc: códigos y mensajes exactos; 409 del segundo registro; 429 de bloqueo y de rate limit.
- Integración: registro → login → refresh → logout → login con nueva contraseña.
- Seguridad: token vencido/revocado; acceso sin token.

## Risks

| Riesgo | Mitigación |
|--------|------------|
| Enumeración de correo en recuperación (A-5) | Mensaje exigido por HU-03; 5/IP/hora, 3/correo/hora, `429 RATE_LIMIT_EXCEDIDO`, `Retry-After`, logs con hash y alerta |
| Refresh mal rotado | Hash, revocación y prueba de reutilización |
| Reloj y expiraciones | `Clock` inyectable y zona Bogotá |
| Doble envío de registro | Transacción + unique + 409 `EMAIL_YA_EXISTE` al perdedor, sin segunda sesión |

## Out of Scope

Login social, verificación de correo, 2FA, recuperación por SMS y gestión de usuarios
administradores.
