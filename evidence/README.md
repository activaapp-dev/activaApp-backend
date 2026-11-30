# Índice de evidencia

Ejecución de referencia: **2026-11-30 UTC** · MySQL **8.0.46** · Flyway **10.22** ·
MongoDB **7.0** · Java 17 · commit **fd19e06** (`main`) · base unificada **`activaapp_db`**.

La evidencia inicial (2026-11-25) cubría V1–V4. Se repetió la ejecución sobre `main` con
V1–V5 y se añadió la migración propuesta V6 (índice de `recordatorios`).

## Resultados ejecutados

| Tema | Archivos |
|---|---|
| Versiones y alcance | `meta.txt`, `informe-validacion.pdf` |
| Entorno producción-like | `prod_entorno.txt`, `prod_tls.txt`, `prod_counts.txt`, `prod_privilegios.txt`, `prod_mongo.txt` (TLS, usuario app sin root, puertos 3308/27018, 115 500 filas) |
| Arranque real | `boot_app.log`, `boot_flyway.txt`, `health_body.json`, `health_headers.txt` |
| Esquema | `schema.sql`, `schema_runtime.sql`, `schema_runtime.diff` (vacío), `schema_activaapp_db.sql`, `er_diagram.mermaid`, `.cols.tsv`, `.fks.tsv` |
| Migraciones | `flyway_history_activaapp_db.txt` (V1–V5), `flyway_activaapp_db.txt`, `flyway_v6_activaapp_db.txt` |
| Datos y consultas | `seed_activaapp_db.txt`, `counts_activaapp_db.txt`, `explain_activaapp_db_before.txt`, `explain_activaapp_db_after.txt`, `explain_activaapp_db.diff` |
| Monitoreo | `monitoreo_activaapp_db.txt` (`ANALYZE TABLE` + `SHOW FULL PROCESSLIST`) |
| Procedimientos/triggers | `scripts/procedimientos-triggers.sql`, `procedimientos_activaapp_db.txt` (consulta multitabla + trigger de auditoría) |
| MongoDB | `scripts/seed-mongo.js`, `mongo_activaapp_db.txt` (2 colecciones, 6 índices, 18 documentos) |
| Privilegios | `privilegios_activaapp_db.txt` (`activaapp_app` con DML, sin DDL) |
| Backup/restore | `backups/activaapp_db.sql`, `restore_counts_activaapp_db.txt` (diff sin diferencias) |
| Rendimiento | `benchmark_result.txt`, `benchmark_wrk.txt`, `benchmark_login.txt` |
| Seguridad | `seguridad/informe.md`, `seguridad/cambios-propuestos.patch`, `seguridad/headers_locales.txt`, `seguridad/tls_mysql_local.txt`, `seguridad/mvn_test_patch.log`, `gitleaks.txt` |
| Incidencias | `errores-soluciones.md` |
| Calidad | `mvn_test_summary.txt`, `mvn_test.log` |
| Integridad | `SHA256SUMS.txt`, `SHA256SUMS.stage.txt` |

## Scripts de reproducción (`scripts/`)

| Script | Uso |
|---|---|
| `run-evidence.sh` | Pipeline inicial V1→V2, seed, conteos, V3→V4, esquema, ER, EXPLAIN |
| `boot-check.sh` | Arranca el backend real con MySQL 8 + MongoDB 7 y captura health/esquema |
| `seed.sql` / `seed-large.sql` | Dataset de prueba; **no ejecutar en producción** |
| `seed-mongo.js` | Crea `activaapp_db` en Mongo con `categorias`, `microcontenidos` e índices |
| `migration/V6__recordatorios_activo_hora.sql` | Índice `(activo, hora)` sobre `recordatorios` |
| `counts.sh` | Conteos + digest antes/después de migrar |
| `verify-migrations.sh` | `migrate`/`validate`/`info` sobre MySQL limpio |
| `verify-schema.sh` | Diff entre esquema en caliente y esquema de migraciones |
| `explain-queries.sql` | Planes `EXPLAIN ANALYZE` de consultas críticas |
| `procedimientos-triggers.sql` | Procedimiento multitabla y trigger de auditoría |
| `scale-bench.sh` | Prueba de volumen ampliado |
| `bench-login.lua` | Carga `POST /api/v1/auth/login` con `wrk` |

## Capturas (`capturas/`)

9 capturas reales generadas el 2026-11-30 desde salida de terminal (y una desde DBeaver),
con contraseñas ocultadas: `01-versiones.png` … `09-dbeaver-conexiones.png`.

## Pendiente que requiere acceso externo

- Desplegar en nube (entorno productivo real; el "producción-like" local ya está documentado).
- Aplicar `seguridad/cambios-propuestos.patch` en `main` y desplegar con TLS de CA de confianza.
- Capturar conexión GUI exitosa en DBeaver (falta Accessibility) y Workbench/Compass.
- Ejecutar la migración V6 sobre datos productivos o reales autorizados.

Detalle item por item en `CHECKLIST_PROCEDIMIENTO.md`.
