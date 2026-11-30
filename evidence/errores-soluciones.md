# Errores y soluciones

Registro de incidencias encontradas durante la ejecución y validación, vinculadas al
commit del repositorio que las resolvió (o marcadas como operativas cuando no aplican).

| Fecha | Paso | Error observado | Causa | Solución | Commit | Evidencia |
|---|---|---|---|---|---|---|
| 2026-11-25 | `run-evidence.sh` | `Table scan on r` en `recordatorios` | Sin índice por `(activo, hora)` | Migración `V6__recordatorios_activo_hora.sql` | `e11b162` | `explain_activaapp_db_before.txt`, `explain_activaapp_db_after.txt`, `explain_activaapp_db.diff` |
| 2026-11-25 | Escaneo de secretos | `gitleaks.txt` sin hallazgos, pero cabeceras de seguridad rotas | Credenciales de desarrollo en `docker-compose.yml`/`.env.example` | Parche de seguridad propuesto; repo ya fijó cabeceras | `fd19e06` (fix cabeceras) | `gitleaks.txt`, `seguridad/cambios-propuestos.patch` |
| 2026-11-30 | `screencapture -x` | `could not create image from display` | Permiso de Screen Recording no concedido | Concedido a Terminal; reintento exitoso | — (operativo) | `capturas/01-versiones.png` … `09-dbeaver-conexiones.png` |
| 2026-11-30 | AppleScript / System Events | `osascript is not allowed assistive access. (-1728)` | Falta permiso de Accessibility | No se automatizaron clics; configuración directa de DBeaver + OCR | — (operativo) | `capturas/09-dbeaver-conexiones.png` |
| 2026-11-30 | DBeaver, `dev-redoblona-*` | `Error initializing tunnel` / `SSH public key (encrypted) authentication failed` | Clave `id_ed25519` con passphrase y agente sin identidades | Config revertida a `PUBLIC_KEY`; fuera del alcance de `activaapp_db` | — (operativo) | Config DBeaver (13 túneles) |
| 2026-11-30 | `mysqldump` | `Access denied; need PROCESS privilege` | Usuario sin `PROCESS` para tablespaces | Añadido `--no-tablespaces` | — (operativo) | `backups/activaapp_db.sql` |
| 2026-11-30 | `docker exec mysql < script.sql` | Consulta sin salida | Falta `-i` para stdin | `docker exec -i ... mysql < script.sql` | — (operativo) | `counts_activaapp_db.txt` |
| 2026-11-30 | `mongosh --quiet < script.js` | Prompts interactivos | `mongosh` trata stdin como sesión | Copiar script y usar `--file` | — (operativo) | `mongo_activaapp_db.txt` |
| 2026-11-30 | Usuario temporal `dbeaver_capture` | Cuenta MySQL sin contraseña | Intentó evitar password en DBeaver | Usuario eliminado; `activaapp` sin password guardada | — (operativo) | `privilegios_activaapp_db.txt` |
| 2026-11-30 | Nombre de base | Checklist `activaapp_db` vs repo `activaapp` | Desajuste documental | Base `activaapp_db` creada con V1–V6, seed y copia Mongo | `ef6c5f2` | `flyway_activaapp_db.txt`, `seed_activaapp_db.txt`, `mongo_activaapp_db.txt` |
| 2026-11-30 | Evidencia V5 | `flyway_history_*` cubría solo V1–V4 | Falta de actualización del repo | V1–V5 y V6 verificadas en runtime | `ef6c5f2` | `flyway_history_activaapp_db.txt`, `flyway_v6_activaapp_db.txt` |
| 2026-11-30 | Evidencia MongoDB | Sin script de colecciones/índices | Falta de artefacto reproducible | Creado `scripts/seed-mongo.js` | `ef6c5f2` | `mongo_activaapp_db.txt`, `capturas/07-colecciones-indices.png` |
| 2026-11-30 | Monitoreo y procedimientos | Sin evidencia de `ANALYZE`/`PROCESSLIST` ni procedure/trigger | No se habían ejecutado | `monitoreo_activaapp_db.txt` y `procedimientos-triggers.sql` | `a56a8b1` | `monitoreo_activaapp_db.txt`, `procedimientos_activaapp_db.txt` |

## Decisiones vinculadas a commits

| Decisión | Commit | Nota |
|---|---|---|
| Cabeceras de seguridad HSTS/headers | `438702d` (add), `fd19e06` (fix remove broken section) | `security/cambios-propuestos.patch` propone el estado final |
| Benchmark de volumen | `e793a2a` | Scripts de benchmark en el repo |
| README y tag de entrega | `889907e` + tag `v0.1.0` | `README.md` en `main` |
| Índice de `recordatorios` (V6) | `e11b162` | Migración aplicada en `activaapp_db` |

## Pendientes que dependen de acceso externo o permisos del sistema

- Verificar clics en DBeaver para capturar conexión GUI exitosa (Accessibility).
- Aplicar en el repo los parches de TLS/HSTS/secretos restantes de `seguridad/cambios-propuestos.patch`.
- Desplegar en nube y capturar TLS real.
- Ejecutar migración V6 sobre datos productivos/reales.
