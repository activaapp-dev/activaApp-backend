# Quickstart: Gestión de Usuario

## Prerrequisitos

Backend con MySQL y migraciones aplicadas; variables `JWT_SECRET`, `SMTP_*` y
`APP_RESET_EXPOSE_TOKEN` definidas.

## Escenarios

1. **Registro válido** → 201, sesión iniciada, redirección al panel con el nombre.
2. **Correo duplicado** (mayúsculas/espacios) → 409 "Este correo ya tiene una cuenta
   registrada.".
3. **Contraseña débil** → 400 con el mensaje de complejidad; confirmación distinta → 400
   "Las contraseñas no coinciden".
4. **Doble envío** → una cuenta y una sesión: primero 201, segundo 409 "Este correo ya tiene
   una cuenta registrada." sin otro token.
5. **Login válido** → 200 con tokens; **credenciales erradas** → 401 "Usuario o contraseña
   inválidos.".
6. **Cinco fallos** → 429 "Demasiados intentos fallidos. Intente de nuevo en 15 minutos.".
7. **Inactividad 30 min** → sesión cerrada.
8. **Refresh** → nuevo par; el token anterior queda revocado; reutilizarlo → 401.
9. **Recuperación** → 202 con enlace; correo inexistente → 404; token vencido → 400; exceso
   (5/IP/hora o 3/correo/hora) → 429 `RATE_LIMIT_EXCEDIDO` con `Retry-After`.
10. **Reset exitoso** → 204, mensaje "Contraseña actualizada correctamente." y login con la
    nueva contraseña.

## Pruebas

```bash
mvn -f backend/pom.xml test -Dtest='*Auth*,*Usuario*'
```
