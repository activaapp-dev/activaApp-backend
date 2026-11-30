#!/usr/bin/env bash
# ---------------------------------------------------------------------------
# Conteos y digest de contenido por tabla (evidencia 6.7 del informe).
#
# Uso:
#   DB_NAME=activaapp DB_USER=... DB_PASS=... ./counts.sh before > counts_before.txt
#   # ... ejecutar la migracion ...
#   DB_NAME=activaapp DB_USER=... DB_PASS=... ./counts.sh after  > counts_after.txt
#   diff -u counts_before.txt counts_after.txt
#
# Variables:
#   DB_HOST (127.0.0.1) DB_PORT (3306) DB_NAME (obligatoria)
#   DB_USER (obligatoria) DB_PASS (obligatoria)
#   DB_SSL (opcional): "required" fuerza --ssl-mode=REQUIRED
#
# Nota: se usa un digest sobre las columnas existentes en la PRIMERA ejecucion
#       (fichero de columnas). Asi, una migracion que solo AGREGA columnas no
#       altera el digest. CHECKSUM TABLE si cambiaria por el ALTER.
# ---------------------------------------------------------------------------
set -euo pipefail

: "${DB_NAME:?Falta DB_NAME}"
: "${DB_USER:?Falta DB_USER}"
: "${DB_PASS:?Falta DB_PASS}"
DB_HOST="${DB_HOST:-127.0.0.1}"
DB_PORT="${DB_PORT:-3306}"
COL_FILE="${COL_FILE:-.counts_columns.txt}"

MYSQL=(mysql --protocol=TCP -h "$DB_HOST" -P "$DB_PORT" -u "$DB_USER" --batch --skip-column-names --default-character-set=utf8mb4 "$DB_NAME")
if [ "${DB_SSL:-}" = "required" ]; then
  MYSQL+=(--ssl-mode=REQUIRED)
fi

export MYSQL_PWD="$DB_PASS"

echo "# generado: $(date -u +%Y-%m-%dT%H:%M:%SZ)"
echo "# host: ${DB_HOST}:${DB_PORT}  base: ${DB_NAME}  ssl: ${DB_SSL:-disabled}"

if "${MYSQL[@]}" -e "SELECT 1 FROM flyway_schema_history LIMIT 1" >/dev/null 2>&1; then
  echo "# flyway_version: $("${MYSQL[@]}" -e "SELECT version FROM flyway_schema_history WHERE success = 1 ORDER BY installed_rank DESC LIMIT 1")"
fi

if [ ! -f "$COL_FILE" ]; then
  echo "# columnas base: $COL_FILE (nuevo snapshot)"
  "${MYSQL[@]}" -e "
    SELECT table_name, GROUP_CONCAT(column_name ORDER BY ordinal_position)
    FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name <> 'flyway_schema_history'
    GROUP BY table_name ORDER BY table_name" > "$COL_FILE"
else
  echo "# columnas base: $COL_FILE (reutilizado)"
fi

echo "# tabla|filas|digest (columnas originales)"
while IFS=$'\t' read -r t cols; do
  rows=$("${MYSQL[@]}" -e "SELECT COUNT(*) FROM \`$t\`")
  list=$(printf '%s' "$cols" | sed 's/,/`,`/g; s/^/`/; s/$/`/')
  digest=$("${MYSQL[@]}" -e "SELECT IFNULL(SUM(CRC32(CONCAT_WS(0x1f, $list))), 0) FROM \`$t\`")
  printf '%s|%s|%s\n' "$t" "$rows" "$digest"
done < "$COL_FILE"
