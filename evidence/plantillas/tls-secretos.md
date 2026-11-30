# Plantilla — TLS, secretos y despliegue

Ejecución documentada en `evidence/seguridad/informe.md`; parche validado en
`evidence/seguridad/cambios-propuestos.patch`. Esta plantilla se conserva como referencia.

## TLS hacia MySQL

```bash
mysql --ssl-mode=REQUIRED -h "$DB_HOST" -u "$DB_USER" -p \
  -e "SHOW SESSION STATUS LIKE 'Ssl_cipher';" "$DB_NAME"
```

Guardar salida en `evidence/tls_mysql.txt`. El valor de `Ssl_cipher` debe ser no vacío.
Comprobar que `SPRING_DATASOURCE_URL` usa `sslMode=REQUIRED`, no `useSSL=false`.

## TLS del API y headers

```bash
curl -sI https://<host>/actuator/health > evidence/tls_headers.txt
```

Debe incluir `Strict-Transport-Security`, `X-Content-Type-Options: nosniff` y
`Referrer-Policy`. Sin HSTS hoy: ver `04-checklist-seguridad.md`.

## Secretos

```bash
gitleaks detect --no-git -v > evidence/gitleaks_final.txt
git log -p -- .env | head > evidence/env_history_check.txt
```

Reglas:

- Contraseñas y JWT solo en gestor de secretos del proveedor o `.env` ignorado.
- Rotar credenciales de desarrollo antes de la entrega.
- Ninguna captura con contraseñas, tokens ni URIs con credenciales.
- Verificar que la app falla si falta `JWT_SECRET`.

## Nube

Capturar en `evidence/cloud/`: proveedor, región, URL pública, certificado TLS,
`GET /actuator/health` = `UP`, y variables de entorno **sin valores**. No subir tokens
de acceso ni kubeconfig.

## Criterios de aceptación

- `Ssl_cipher` no vacío y conexión sin TLS rechazada.
- HSTS presente en producción.
- `gitleaks` sin hallazgos tras los cambios.
