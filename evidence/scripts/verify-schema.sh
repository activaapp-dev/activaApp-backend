#!/usr/bin/env bash
# ---------------------------------------------------------------------------
# Evidencia 6.2: contrasta el esquema de la base REAL con el esquema que
# producen las migraciones Flyway sobre un MySQL 8 limpio.
#
# Uso:
#   DB_NAME=activaapp DB_USER=... DB_PASS=... ./verify-schema.sh \
#       [./backend/src/main/resources/db/migration]
#
# Salidas en ./evidence/:
#   schema_migraciones.sql   (referencia generada por Flyway)
#   schema_real.sql          (volcado de la base real)
#   schema.diff              (diferencia normalizada)
#
# Requisitos: docker y cliente mysqldump en el host.
# ---------------------------------------------------------------------------
set -euo pipefail

MIG_DIR="${1:-./backend/src/main/resources/db/migration}"
MIG_DIR="$(cd "$MIG_DIR" && pwd)"
OUT_DIR="${OUT_DIR:-./evidence}"

: "${DB_NAME:?Falta DB_NAME}"
: "${DB_USER:?Falta DB_USER}"
: "${DB_PASS:?Falta DB_PASS}"
DB_HOST="${DB_HOST:-127.0.0.1}"
DB_PORT="${DB_PORT:-3306}"

command -v mysqldump >/dev/null || { echo "ERROR: falta mysqldump en el host"; exit 1; }

DB_C="activaapp-schema-db"
NET="activaapp-schema-net"
REF_DB="activaapp_schema_ref"
ROOT_PASS="$(openssl rand -hex 16)"
FLYWAY_IMG="${FLYWAY_IMG:-flyway/flyway:10}"

mkdir -p "$OUT_DIR"
cleanup() {
  docker rm -f "$DB_C" >/dev/null 2>&1 || true
  docker network rm "$NET" >/dev/null 2>&1 || true
}
trap cleanup EXIT

echo "== 1/5 Levantando MySQL 8 de referencia =="
docker network create "$NET" >/dev/null
docker run -d --name "$DB_C" --network "$NET" \
  -e MYSQL_ROOT_PASSWORD="$ROOT_PASS" -e MYSQL_DATABASE="$REF_DB" \
  mysql:8.0 --character-set-server=utf8mb4 --collation-server=utf8mb4_0900_ai_ci >/dev/null

for i in $(seq 1 60); do
  docker exec "$DB_C" mysqladmin ping -h 127.0.0.1 -uroot -p"$ROOT_PASS" --silent >/dev/null 2>&1 && break
  sleep 2
  [ "$i" -eq 60 ] && { echo "ERROR: MySQL no respondio"; exit 1; }
done

JDBC="jdbc:mysql://${DB_C}:3306/${REF_DB}?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC"

echo "== 2/5 Aplicando migraciones =="
docker run --rm --network "$NET" -v "${MIG_DIR}:/flyway/sql:ro" "$FLYWAY_IMG" \
  -url="$JDBC" -user=root -password="$ROOT_PASS" -connectRetries=30 \
  -locations=filesystem:/flyway/sql migrate >/dev/null

echo "== 3/5 Volcando esquemas (sin datos) =="
docker exec "$DB_C" mysqldump -uroot -p"$ROOT_PASS" --no-data --compact --skip-dump-date "$REF_DB" \
  > "$OUT_DIR/schema_migraciones.sql"
MYSQL_PWD="$DB_PASS" mysqldump --protocol=TCP -h "$DB_HOST" -P "$DB_PORT" -u "$DB_USER" \
  --no-data --compact --skip-dump-date "$DB_NAME" > "$OUT_DIR/schema_real.sql"

normalize() {
  sed -E \
    -e '/^--/d' \
    -e '/^\/\*!/d' \
    -e '/^SET /d' \
    -e '/^DELIMITER /d' \
    -e 's/ AUTO_INCREMENT=[0-9]+//g' \
    -e 's/\/\*!5001[0-9] [^*]*\*\///g' \
    -e 's/[[:space:]]+$//' \
    -e '/^$/d' "$1"
}

echo "== 4/5 Normalizando y comparando =="
normalize "$OUT_DIR/schema_migraciones.sql" > "$OUT_DIR/.schema_migraciones.norm"
normalize "$OUT_DIR/schema_real.sql"        > "$OUT_DIR/.schema_real.norm"

if diff -u "$OUT_DIR/.schema_migraciones.norm" "$OUT_DIR/.schema_real.norm" > "$OUT_DIR/schema.diff"; then
  echo "OK: el modelo ejecutado coincide con el modelo de las migraciones."
  echo "diff vacio -> evidencia/$OUT_DIR/schema.diff"
else
  echo "DIFERENCIAS encontradas (ver ${OUT_DIR}/schema.diff):"
  head -80 "$OUT_DIR/schema.diff"
  exit 2
fi

echo "== 5/5 Listo =="
echo "Artefactos: $OUT_DIR/schema_migraciones.sql, $OUT_DIR/schema_real.sql, $OUT_DIR/schema.diff"
