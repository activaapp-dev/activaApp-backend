# Seguridad, TLS y secretos

## Cambios propuestos

`cambios-propuestos.patch` contiene tres cambios aplicables sobre `main`:

1. `SecurityConfig.java`: HSTS (`max-age=31536000; includeSubDomains`), `X-Frame-Options: DENY` y CSP.
2. `infra/docker-compose.yml`: contraseñas de MySQL/MongoDB via variables obligatorias; nombre de base `activaapp_db`.
3. `.env.example`: `sslMode=REQUIRED` para MySQL, `tls=true` para MongoDB y secretos sin valores literales.

Verificación: `git apply --check` OK; `mvn test` sobre el parche aplicado: `exit=0` (`mvn_test_patch.log`).

## Headers verificados

`headers_locales.txt`: con `X-Forwarded-Proto: https` el backend parcheado responde:

- `Strict-Transport-Security: max-age=31536000 ; includeSubDomains`
- `X-Content-Type-Options: nosniff`
- `X-Frame-Options: DENY`
- `Content-Security-Policy: default-src 'self'; frame-ancestors 'none'`

HSTS no aparece sobre HTTP plano; es comportamiento esperado de Spring Security.

## TLS de base de datos

`tls_mysql_local.txt`: `have_ssl=YES`, pero `Ssl_cipher` vacío en la conexión local porque el compose no habilita TLS. El parche cambia la URL a `sslMode=REQUIRED`; la validación real requiere despliegue con certificados.

## Secretos

- `gitleaks.txt`: 0 hallazgos.
- `cambios-propuestos.patch`: elimina contraseñas literales de compose y `.env.example`.
- Ninguna captura ni evidencia contiene contraseñas, tokens ni URIs con credenciales.

## Bloqueos

- No hay credenciales de proveedor para desplegar en nube ni certificado público: no se puede capturar TLS real ni `https://<host>/actuator/health`.
- El parche está validado pero no aplicado en `main` (sin permisos de push).
