# Plantilla — capturas de entorno y conexiones

Ya hay 9 capturas reales en `evidence/capturas/`, generadas el 2026-11-30 desde salida de
terminal (no desde GUI). Esta plantilla conserva la convención de nombres y lo que falta:
las capturas de DBeaver/Workbench/Compass siguen pendientes.

| Archivo | Estado |
|---|---|
| `01-versiones.png` | Generada (versiones reales) |
| `02-servicios.png` | Generada (contenedores `healthy`) |
| `03-puertos.png` | Generada (`lsof` real) |
| `04-conexion-mysql.png` | Generada por CLI, usuario `activaapp` |
| `05-conexion-mongo.png` | Generada por CLI, usuario `activaapp` |
| `06-tablas-indices.png` | Generada (tablas, índices, FKs) |
| `07-colecciones-indices.png` | Generada (`microcontenidos` + índices) |
| `08-resultados-consultas.png` | Generada (conteos, V5, EXPLAIN) |
| `09-dbeaver-conexiones.png` | Generada desde DBeaver: conexiones `activaapp_db-local-mysql` y `activaapp_db-local-mongo` creadas. No prueba conexión exitosa por GUI. |

Convención original:

| Archivo | Contenido |
|---|---|
| `01-versiones.png` | Salida de `mysql --version`, `mongod --version`, `java -version`, `docker --version` en la misma terminal. |
| `02-servicios.png` | `docker compose -f infra/docker-compose.yml ps` con MySQL y Mongo `healthy`. |
| `03-puertos.png` | `lsof -nP -iTCP:3306 -iTCP:27017 -sTCP:LISTEN`. |
| `04-conexion-mysql.png` | Conexión correcta a MySQL; ocultar el campo de contraseña. Pendiente: versión GUI. |
| `05-conexion-mongo.png` | Conexión correcta a MongoDB; ocultar URI con credenciales. Pendiente: versión Compass. |
| `06-tablas-indices.png` | Listado de tablas/índices/FKs. |
| `07-colecciones-indices.png` | Listado de colecciones e índices de MongoDB. |
| `08-resultados-consultas.png` | Resultado de las consultas de prueba. |

Reglas:

- Ninguna captura debe mostrar contraseñas, tokens, JWT ni URIs con credenciales.
- Usar el usuario de aplicación, nunca `root`.
- Registrar fecha, commit y nombre de la base en `capturas/README.md`.

```bash
mkdir -p evidence/capturas
mysql --version
mongod --version || docker exec activaapp-mongo mongod --version
java -version
docker compose -f infra/docker-compose.yml ps
lsof -nP -iTCP:3306 -iTCP:27017 -sTCP:LISTEN
```
