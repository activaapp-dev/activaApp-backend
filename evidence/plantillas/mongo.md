# Plantilla — MongoDB: colecciones, seed e índices

Ejecución real en `evidence/scripts/seed-mongo.js` y `evidence/mongo_activaapp_db.txt`
sobre la base `activaapp_db`: `categorias`, `microcontenidos` y 6 índices.
Esta plantilla se conserva como referencia.

## Verificación en mongosh

```bash
read -s MONGO_PASS
DB=activaapp_db
URI="mongodb://127.0.0.1:27017/$DB?authSource=admin"
mongosh "$URI" -u activaapp_app -p "$MONGO_PASS" --eval '
  print("version=" + db.adminCommand({buildInfo:1}).version);
  printjson(db.getCollectionNames());
  db.getCollectionNames().forEach(c => printjson(db[c].getIndexes()));
'
```

Guardar la salida en `evidence/mongo_collections_indices.txt` y la captura en
`evidence/capturas/07-colecciones-indices.png`.

## Datos semilla

Si los microcontenidos se cargan con un script de aplicación, añadir el script real al
repo o documentar su ubicación y ejecutar:

```bash
# sustituir por el comando real del proyecto
# node scripts/seed-microcontenidos.js
```

Registrar en `evidence/mongo_seed_summary.txt`: colección, documentos insertados y fecha.

## Criterios de aceptación

- `ping` OK con usuario no root.
- Colecciones esperadas presentes.
- Índices de `MongoIndexConfig` visibles en `getIndexes()`.
- Sin credenciales en los archivos de evidencia.
