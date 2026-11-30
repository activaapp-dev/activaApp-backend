# Plantilla — índice propuesto para `recordatorios`

Ejecución final en `evidence/explain_activaapp_db_before.txt`,
`evidence/explain_activaapp_db_after.txt` y `evidence/explain_activaapp_db.diff`.
El índice `(activo, hora)` está aplicado como `scripts/migration/V6__recordatorios_activo_hora.sql`.
Esta plantilla se conserva como referencia del procedimiento.

## 1. Antes

```bash
mysql -u activaapp_app -p activaapp_db < scripts/explain-queries.sql \
  > evidence/indices_before.txt
```

Guardar también `SHOW INDEX FROM recordatorios;`.

## 2. Crear el índice con migración nueva (forward-only)

```sql
-- backend/src/main/resources/db/migration/V6__recordatorios_idx_activo_hora.sql
CREATE INDEX idx_recordatorios_activo_hora ON recordatorios (activo, hora);
```

No editar migraciones ya aplicadas. Si el repo ya tiene otra V6, usar el siguiente número
libre y coordinar con el equipo.

## 3. Después

```bash
mysql -u activaapp_app -p activaapp_db < scripts/explain-queries.sql \
  > evidence/indices_after.txt
diff -u evidence/indices_before.txt evidence/indices_after.txt \
  > evidence/indices.diff
```

Guardar en `evidence/indices_result.txt`: plan antes/después, filas examinadas,
tiempo y número de filas devueltas (debe ser idéntico).

## Criterios de aceptación

- El plan pasa de `Table scan` a `Index range scan` / `Index lookup`.
- Las filas devueltas no cambian.
- `flyway validate` sigue en OK.
