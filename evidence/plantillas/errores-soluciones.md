# Plantilla — errores y soluciones

Registro final en `evidence/errores-soluciones.md`. Esta plantilla se conserva solo como referencia.

| Fecha | Comando / paso | Error observado | Causa | Solución | Evidencia |
|---|---|---|---|---|---|
| 2026-11-25 | `run-evidence.sh` | `Table scan` en `recordatorios` | Sin índice por `(activo, hora)` | Propuesta en `plantillas/indices.md` | `explain.txt` |
| 2026-11-25 | Escaneo de secretos | 0 hallazgos en gitleaks | Credenciales de desarrollo en compose | Parches en `04-checklist-seguridad.md` | `gitleaks.txt` |
| | | | | | |

Además, documentar estos desajustes detectados en la revisión:

1. `SHA256SUMS.txt` referencia `boot_app.log` y `mvn_test.log`, ausentes en el repo;
   este paquete los aporta y sus hashes coinciden.
2. V1–V5 verificadas en runtime y V6 propuesta/aplicada localmente.
3. Base unificada como `activaapp_db` en MySQL y MongoDB.
4. Colecciones, índices y seed de MongoDB documentados.
