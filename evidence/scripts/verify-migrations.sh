#!/usr/bin/env bash
# ---------------------------------------------------------------------------
# Evidencia 6.4: aplica las migraciones Flyway sobre un MySQL 8 limpio y
# valida el historial. No toca ninguna base existente ni el repositorio.
#
# Uso:
#   ./verify-migrations.sh [/ruta/a/backend/src/main/resources/db/migration]
#
# Requisitos: docker en ejecucion.
# ---------------------------------------------------------------------------
set -euo pipefail

MIG_DIR="${1:-./backend/src/main/resources/db/migration}"
MIG_DIR="$(cd "$MIG_DIR" && pwd)"

DB_NAME="activaapp_flyway_check"
NET="activaapp-flyway-net"
DB_C="activaapp-flyway-db"
ROOT_PASS="$(openssl rand -hex 16)"
FLYWAY_IMG="${FLYWAY_IMG:-flyway/flyway:10}"

cleanup() {
  docker rm -f "$DB_C" >/dev/null 2>&1 || true
  docker network rm "$NET" >/dev/null 2>&1 || true
}
trap cleanup EXIT

echo "== 1/5 MySQL 8 limpio =="
docker network create "$NET" >/dev/null
docker run -d --name "$DB_C" --network "$NET" \
  -e MYSQL_ROOT_PASSWORD="$ROOT_PASS" \
  -e MYSQL_DATABASE="$DB_NAME" \
  mysql:8.0 \
  --character-set-server=utf8mb4 --collation-server=utf8mb4_0900_ai_ci >/dev/null

echo "== 2/5 Esperando disponibilidad =="
for i in $(seq 1 60); do
  if docker exec "$DB_C" mysqladmin ping -h 127.0.0.1 -uroot -p"$ROOT_PASS" --silent >/dev/null 2>&1; then
    break
  fi
  sleep 2
  [ "$i" -eq 60 ] && { echo "ERROR: MySQL no respondio"; exit 1; }
done

JDBC="jdbc:mysql://${DB_C}:3306/${DB_NAME}?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC"

echo "== 3/5 flyway migrate =="
docker run --rm --network "$NET" -v "${MIG_DIR}:/flyway/sql:ro" "$FLYWAY_IMG" \
  -url="$JDBC" -user=root -password="$ROOT_PASS" \
  -connectRetries=30 -locations=filesystem:/flyway/sql \
  migrate

echo "== 4/5 flyway validate =="
docker run --rm --network "$NET" -v "${MIG_DIR}:/flyway/sql:ro" "$FLYWAY_IMG" \
  -url="$JDBC" -user=root -password="$ROOT_PASS" \
  -locations=filesystem:/flyway/sql \
  validate

echo "== 5/5 flyway info =="
docker run --rm --network "$NET" -v "${MIG_DIR}:/flyway/sql:ro" "$FLYWAY_IMG" \
  -url="$JDBC" -user=root -password="$ROOT_PASS" \
  -locations=filesystem:/flyway/sql \
  info

echo
echo "OK: migraciones aplicadas y validadas sobre MySQL 8."
