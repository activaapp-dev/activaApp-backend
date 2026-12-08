# Tasks: Gestión de Usuario

**Input**: `specs/001-gestion-usuario/spec.md` · **Prereqs**: F1 (fundacional)

## Phase 1 — Tests (escribir primero)

- [x] T101 [P] [US1] Registro: correo normalizado, duplicado case-insensitive, doble envío
- [x] T102 [P] [US1] Registro: contraseña 2/4 rechaza, 3/4 acepta, confirmación distinta
- [x] T103 [P] [US2] Login: mensaje genérico, campos vacíos, correo inválido, 5 fallos/15 min
- [ ] T104 [P] [US2] Refresh: rotación, revocación y reutilización rechazada
- [ ] T105 [P] [US3] Reset: token vigente, expirado, reutilizado y correo inexistente
- [ ] T106 [P] [US1-3] Mensajes exactos de CU01–CU03/HU-01–HU-03

## Phase 2 — Implementación

- [x] T107 [US1] Entidades `Usuario`, `RefreshToken`, `PasswordResetToken` + repositorios
- [x] T108 [US1] DTOs de registro/login/refresh/reset con validaciones
- [x] T109 [US1] `AuthService.registrar()` transaccional, BCrypt y auto-login
- [x] T110 [US2] `AuthService.login()` con bloqueo y reset del contador
- [x] T111 [US2] `AuthService.refresh()` rotativo y `logout()`
- [x] T112 [US3] `PasswordResetService` con token hasheado de 30 min y SMTP
- [x] T113 [US1-3] `AuthController` y `UsuarioController` (`/usuarios/me`)
- [ ] T114 [US1-3] Páginas Login, Register, ForgotPassword, ResetPassword  (Pendiente = frontend)
- [ ] T115 [US1-3] `AuthContext`, guardas de ruta y temporizador de 30 min de inactividad  (Pendiente  = frontend)

## Dependencies

T107 → T108 → T109 → T110 → T111 → T113 → T114. T112 en paralelo tras T107.
T115 tras T113.

## Checkpoint

Registro, login, refresh, bloqueo y recuperación funcionando con mensajes exactos; tests
verdes y logs sin secretos.
