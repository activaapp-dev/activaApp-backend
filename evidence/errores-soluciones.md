# Errores y soluciones

Registro de incidencias encontradas durante la ejecución y validación.

| Fecha | Comando / paso | Error observado | Causa | Solución | Evidencia |
|---|---|---|---|---|---|
| 2026-11-25 | `run-evidence.sh` | `Table scan on r` en `recordatorios` | Sin índice por `(activo, hora)` | Migración `V6__recordatorios_activo_hora.sql` aplicada | `explain_activaapp_db_before.txt`, `explain_activaapp_db_after.txt`, `explain_activaapp_db.diff` |
| 2026-11-25 | Escaneo de secretos | `gitleaks.txt` sin hallazgos | Credenciales de desarrollo en `docker-compose.yml` y `.env.example` | Parches propuestos en `plantillas/tls-secretos.md`; falta aplicación en el repo | `gitleaks.txt` |
| 2026-11-30 | `screencapture -x` | `could not create image from display` | Permiso de Screen Recording no concedido al proceso padre | Se concedió el permiso a Terminal; reintento exitoso | `capturas/01-versiones.png` … `09-dbeaver-conexiones.png` |
| 2026-11-30 | AppleScript / System Events | `osascript is not allowed assistive access. (-1728)` | Falta permiso de Accessibility | No se pudo automatizar clics; se usó configuración directa de DBeaver y OCR para verificar capturas | `capturas/09-dbeaver-conexiones.png` |
| 2026-11-30 | DBeaver, conexiones `dev-redoblona-*` | `Error initializing tunnel` / `SSH public key (encrypted) authentication failed` / `Exhausted available authentication methods` | Clave `~/.ssh/id_ed25519` con passphrase y agente sin identidades | Tunnel configurado para `AGENT`; usuario cargando clave con `ssh-add --apple-use-keychain ~/.ssh/id_ed25519` | Configuración de DBeaver (13 túneles) |
| 2026-11-30 | `mysqldump` de `activaapp_db` | `Access denied; you need (at least one of) the PROCESS privilege(s)` | Usuario `activaapp` sin privilegio `PROCESS` para tablespaces | Añadido `--no-tablespaces` | `backups/activaapp_db.sql` |
| 2026-11-30 | `docker exec mysql < script.sql` | Consulta sin salida | Falta `-i` para mantener stdin abierto | `docker exec -i ... mysql < script.sql` | `counts_activaapp_db.txt` |
| 2026-11-30 | `mongosh --quiet < script.js` | Prompts interactivos en la salida | `mongosh` trata stdin como sesión interactiva | Copiar script al contenedor y usar `--file` | `mongo_activaapp_db.txt` |
| 2026-11-30 | Usuario temporal `dbeaver_capture` | Cuenta MySQL sin contraseña creada para captura GUI | Intentó evitarse solicitud de password en DBeaver | Usuario eliminado; DBeaver usa `activaapp` sin password guardada | `privilegios_activaapp_db.txt` |
| 2026-11-30 | Nombre de base | Checklist pedía `activaapp_db`, repo usaba `activaapp` | Desajuste documental | Creada `activaapp_db` con V1–V6, seed y copia Mongo | `flyway_activaapp_db.txt`, `seed_activaapp_db.txt`, `mongo_activaapp_db.txt` |
| 2026-11-30 | Evidencia V5 | `flyway_history_*` solo cubría V1–V4 | Falta de actualización del repo | V1–V5 y V6 verificadas en runtime | `flyway_history_activaapp_db.txt`, `flyway_v6_activaapp_db.txt` |
| 2026-11-30 | Evidencia MongoDB | No había script de colecciones/índices | Falta de artefacto reproducible | Creado `scripts/seed-mongo.js` con `categorias`, `microcontenidos` e índices | `mongo_activaapp_db.txt`, `capturas/07-colecciones-indices.png` |

Desajustes resueltos:

1. `boot_app.log` y `mvn_test.log` aportados por este paquete.
2. V5 aplicada y verificada en `activaapp_db`.
3. Base unificada como `activaapp_db` en MySQL y MongoDB.
4. Colecciones, índices y semilla de MongoDB documentados.

Pendientes que dependen de acceso externo o permisos del sistema:

- Verificar clics en DBeaver para capturar conexión GUI exitosa (Accessibility).
- Aplicar en el repo los parches de TLS/HSTS/secretos propuestos en `plantillas/tls-secretos.md`.
- Desplegar en nube y capturar TLS real.
- Ejecutar migración sobre datos productivos/reales.
- Publicar `README.md` en `main` y crear tag de entrega (sin credenciales de push).
