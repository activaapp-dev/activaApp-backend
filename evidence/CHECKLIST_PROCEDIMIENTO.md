# Checklist del procedimiento — estado de la evidencia

Leyenda: **OK** = ejecutado y verificado · **PARCIAL** = hay parte de la evidencia ·
**PENDIENTE** = no existe; completar con `plantillas/`.

## 5. Procedimiento que debe realizar el equipo

### Primera parte: preparar el entorno

| # | Ítem | Estado | Evidencia / acción pendiente |
|---|---|---|---|
| 1 | MySQL 8+ y MongoDB 7+ | OK | `meta.txt` + `capturas/01-versiones.png` (MySQL 8.0.46, MongoDB 7.0.48, Java 17). |
| 2 | Puertos 3306 y 27017 | OK | `capturas/02-servicios.png` y `capturas/03-puertos.png` (ambos `healthy`, puertos en escucha). |
| 3 | Variables de entorno sin contraseñas en GitHub | OK | `.env.example` + `.gitignore` + `gitleaks.txt` (0 hallazgos). Revisar que no se suba `.env`. |
| 4 | Servicios o contenedores iniciados | OK | `boot_app.log`, `boot_flyway.txt`, `health_body.json`. |
| 5 | Capturas de versiones y estado de servicios | OK | `capturas/01-versiones.png`, `02-servicios.png`, `03-puertos.png`. |

### Segunda parte: crear las conexiones

| # | Ítem | Estado | Evidencia / acción pendiente |
|---|---|---|---|
| 1 | Abrir DBeaver / Workbench / Compass | PARCIAL | DBeaver con `activaapp_db-local-mysql` y `activaapp_db-local-mongo`; ver `capturas/09-dbeaver-conexiones.png`. Falta Workbench/Compass. |
| 2 | Conexión de MySQL | OK (CLI) / PENDIENTE (GUI) | `capturas/04-conexion-mysql.png`, `seed_activaapp_db.txt`. No se pudo verificar el clic en DBeaver sin Accessibility. |
| 3 | Conexión de MongoDB | OK (CLI) / PENDIENTE (GUI) | `capturas/05-conexion-mongo.png`, `mongo_activaapp_db.txt` (`activaapp_db`: 6 colecciones/categorías documentadas, 12 microcontenidos). Falta Compass. |
| 4 | Comprobar cada conexión | OK | `capturas/04-conexion-mysql.png`, `05-conexion-mongo.png`, `07-colecciones-indices.png`, `mongo_activaapp_db.txt`. |
| 5 | No usar `root` para la aplicación | OK | `activaapp_app` con DML y sin DDL en `privilegios_activaapp_db.txt`; `root` solo para migraciones/backup. |
| 6 | Capturas sin mostrar contraseñas | OK | Contraseñas ocultadas en todas las capturas y evidencias. |

### Tercera parte: crear y comprobar la base

| # | Ítem | Estado | Evidencia / acción pendiente |
|---|---|---|---|
| 1 | Crear `activaapp_db` | OK | `flyway_activaapp_db.txt` (V1–V5) y `flyway_v6_activaapp_db.txt` (V6). |
| 2 | Ejecutar script de tablas | OK | `schema_activaapp_db.sql` (14 tablas), `flyway_history_activaapp_db.txt`. |
| 3 | Ejecutar script de colecciones | OK | `scripts/seed-mongo.js` y `mongo_activaapp_db.txt` (`categorias`, `microcontenidos`, 6 índices). |
| 4 | Cargar el seed | OK | `seed_activaapp_db.txt` (12 351 filas) y `mongo_activaapp_db.txt` (18 documentos). |
| 5 | Verificar tablas, colecciones, índices y restricciones | OK | `tablas_size_activaapp_db.tsv`, `capturas/06-tablas-indices.png`, `07-colecciones-indices.png`. |
| 6 | Ejecutar consultas de prueba | OK | `explain_activaapp_db_before.txt` y `explain_activaapp_db_after.txt` (7 consultas). |
| 7 | Guardar los resultados | OK | `counts_activaapp_db.txt`, `explain_activaapp_db.diff`, `capturas/08-resultados-consultas.png`. |

### Cuarta parte: pruebas técnicas

| # | Ítem | Estado | Evidencia / acción pendiente |
|---|---|---|---|
| 1 | Consultas de varias tablas | OK | Procedimiento `sp_resumen_progreso` (usuarios+habitos+registros) en `procedimientos_activaapp_db.txt`; trigger de auditoría `trg_usuarios_after_update`. |
| 2 | Revisar plan de ejecución | OK | Se detectó `Table scan on r` en `recordatorios`. |
| 3 | Crear los índices necesarios | OK | `V6__recordatorios_activo_hora.sql` aplicada; ver `flyway_v6_activaapp_db.txt`. |
| 4 | Comparar resultado antes y después | OK | `explain_activaapp_db.diff`: `Table scan` -> `Index range scan`; `counts_activaapp_db_after_index.txt` sin cambios de datos. |
| 5 | Probar usuarios y privilegios | OK | `privilegios_activaapp_db.txt`: DML permitido, DDL denegado. |
| 6 | Realizar un backup | OK | `backups/activaapp_db.sql`. |
| 7 | Restaurar en base de prueba | OK | `restore_counts_activaapp_db.txt`: diff sin diferencias. |
| 8 | Registrar errores y soluciones | OK | `errores-soluciones.md`. |

## 6. Evidencias pendientes de validación oficial

| # | Ítem | Estado | Evidencia / acción pendiente |
|---|---|---|---|
| 6.1 | Repo o manual técnico oficial | PARCIAL | Borrador en `stage-para-repo/README.md`; falta publicarlo en `main` y tag (sin credenciales de push). |
| 6.2 | Modelo ejecutado = modelo real | OK | `schema_runtime.diff` vacío + `schema_activaapp_db.sql` y conteos sobre `activaapp_db`. |
| 6.3 | Entorno productivo o nube | PARCIAL | Local con health `UP`; sin credenciales de proveedor para desplegar y capturar TLS real. |
| 6.4 | Migraciones e historial | OK | V1–V5 en `flyway_history_activaapp_db.txt` y V6 en `flyway_v6_activaapp_db.txt`. |
| 6.5 | Protección de sensibles, TLS, secretos | PARCIAL | Parche validado (`seguridad/informe.md`), HSTS verificado con proxy HTTPS simulado, gitleaks 0; sin despliegue ni TLS real. |
| 6.6 | Volumen representativo | OK | 12 351 filas + `benchmark_result.txt` (health 1750 req/s, login 21 req/s). |
| 6.7 | Migración real y comparación de conteos | PARCIAL | V5→V6 sobre dataset real local: 0 filas perdidas y digest idéntico; falta migración en datos productivos. |

## Prioridad sugerida

1. Publicar `README.md` en `main` y crear un tag de entrega (requiere permisos de push).
2. Aplicar `seguridad/cambios-propuestos.patch` en `main` y desplegar con TLS real.
3. Cargar la clave SSH en el agente y capturar conexión GUI exitosa en DBeaver (requiere Accessibility).
4. Ejecutar la migración V6 sobre datos productivos o reales autorizados.
