# Plantilla — backup y restauración

Ejecución real en `evidence/backups/activaapp_db.sql` y
`evidence/restore_counts_activaapp_db.txt` (diff sin diferencias).
Esta plantilla se conserva como referencia. Nunca publicar volcados con datos reales.

## Backup MySQL

```bash
read -s DB_PASS
mysqldump -h 127.0.0.1 -u activaapp_app -p"$DB_PASS" \
  --single-transaction --routines --triggers --set-gtid-purged=OFF \
  activaapp_db > evidence/backup_activaapp_db.sql
shasum -a 256 evidence/backup_activaapp_db.sql > evidence/backup_sha256.txt
```

Registrar en `evidence/backup_meta.txt`: fecha, `VERSION()`, número de tablas y
conteo total de filas.

## Restauración en base de prueba

```bash
mysql -u activaapp_migrator -p -e 'CREATE DATABASE activaapp_db_restore;'
mysql -u activaapp_migrator -p activaapp_db_restore < evidence/backup_activaapp_db.sql
```

## Comparación

```bash
DB_NAME=activaapp_db DB_USER=activaapp_app scripts/counts.sh before > evidence/restore_before.txt
DB_NAME=activaapp_db_db_restore DB_USER=activaapp_app scripts/counts.sh after > evidence/restore_after.txt
diff -u evidence/restore_before.txt evidence/restore_after.txt > evidence/restore.diff
```

Si `counts.sh` no permite cambiar de base, adaptar el script con una variable `DB_NAME`
y documentar el cambio. Guardar el resultado en `evidence/restore_result.txt`.

## Backup MongoDB (si hay colecciones)

```bash
mongodump --uri "mongodb://127.0.0.1:27017/activaapp_db?authSource=admin" \
  --out evidence/mongodump
mongorestore --uri "mongodb://127.0.0.1:27017/activaapp_db_restore?authSource=admin" \
  evidence/mongodump/activaapp
```

## Criterios de aceptación

- `restore.diff` vacío o explicado.
- El SHA256 del backup coincide con el registrado.
- La base restaurada arranca con el perfil `prod` y `/actuator/health` = `UP`.
