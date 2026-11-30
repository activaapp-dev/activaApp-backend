# Plantilla — conexiones (MySQL y MongoDB)

Completar con datos reales sin pegar secretos. Estado actual: MySQL probado por scripts;
MongoDB solo configurado, sin evidencia de cliente.

## MySQL

```bash
read -s DB_PASS
mysql -h 127.0.0.1 -P 3306 -u activaapp_app -p"$DB_PASS" \
  --database=activaapp_db -e "SELECT DATABASE(), CURRENT_USER(), VERSION();"
```

En DBeaver/Workbench: crear conexión con el usuario de aplicación, probar conexión y
capturar solo el panel de éxito. `@localhost` y `127.0.0.1` no son equivalentes para
privilegios; documentar cuál se usa.

## MongoDB

```bash
read -s MONGO_PASS
mongosh "mongodb://127.0.0.1:27017/activaapp_db?authSource=admin" \
  --username activaapp_app --password "$MONGO_PASS" \
  --eval 'db.adminCommand({ping:1}); printjson(db.getCollectionNames())'
```

En Compass: usar los mismos credenciales, verificar `ping` y capturar la lista de
colecciones. Guardar la salida en `evidence/conexiones/`.

## Criterios de aceptación

- `CURRENT_USER()` devuelve el usuario de aplicación, no `root`.
- `ping` de MongoDB devuelve `ok: 1`.
- Ninguna captura ni archivo contiene la contraseña.
