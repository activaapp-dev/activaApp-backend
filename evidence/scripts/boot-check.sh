#!/usr/bin/env bash
# ---------------------------------------------------------------------------
# Evidencia 6.2 / 6.3 (local): arranca el backend real contra MySQL 8 y
# MongoDB 7 en contenedores, espera /actuator/health y captura:
#   - salida de arranque y Flyway
#   - cabeceras HTTP de /actuator/health
#   - dump del esquema en caliente + diff contra el esquema de migraciones
#
# Uso: ./boot-check.sh [ruta/al/jar] [ruta/db/migration]
# Requisitos: docker, java 17.
# ---------------------------------------------------------------------------
set -euo pipefail

JAR="${1:-../build/backend/target/activaapp-backend-0.1.0.jar}"
MIG_DIR="$(cd "${2:-../activaApp-backend/backend/src/main/resources/db/migration}" && pwd)"
OUT="$(cd "$(dirname "$0")/.." && pwd)/evidence"
JAR="$(cd "$(dirname "$JAR")" && pwd)/$(basename "$JAR")"

MYSQL_C="activaapp-boot-mysql"
MONGO_C="activaapp-boot-mongo"
MYSQL_PORT=13307
MONGO_PORT=17018
ROOT_PASS="$(openssl rand -hex 16)"
JWT="$(openssl rand -base64 48 | tr -d '\n')"
APP_PID=""

mkdir -p "$OUT"
cleanup() {
  [ -n "$APP_PID" ] && kill "$APP_PID" >/dev/null 2>&1 || true
  docker rm -f "$MYSQL_C" "$MONGO_C" >/dev/null 2>&1 || true
}
trap cleanup EXIT

echo "== 1/6 Infraestructura =="
docker rm -f "$MYSQL_C" "$MONGO_C" >/dev/null 2>&1 || true
docker run -d --name "$MYSQL_C" -p "${MYSQL_PORT}:3306" \
  -e MYSQL_ROOT_PASSWORD="$ROOT_PASS" -e MYSQL_DATABASE=activaapp \
  mysql:8.0 --character-set-server=utf8mb4 --collation-server=utf8mb4_0900_ai_ci >/dev/null
docker run -d --name "$MONGO_C" -p "${MONGO_PORT}:27017" mongo:7.0 >/dev/null

for i in $(seq 1 60); do
  docker exec "$MYSQL_C" mysqladmin ping -h 127.0.0.1 -uroot -p"$ROOT_PASS" --silent >/dev/null 2>&1 && break
  sleep 2; [ "$i" -eq 60 ] && { echo "ERROR: MySQL no respondio"; exit 1; }
done
sleep 5

echo "== 2/6 Arrancando backend (perfil prod) =="
SPRING_PROFILES_ACTIVE=prod \
SPRING_DATASOURCE_URL="jdbc:mysql://127.0.0.1:${MYSQL_PORT}/activaapp?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Bogota" \
SPRING_DATASOURCE_USERNAME=root \
SPRING_DATASOURCE_PASSWORD="$ROOT_PASS" \
SPRING_DATA_MONGODB_URI="mongodb://127.0.0.1:${MONGO_PORT}/activaapp" \
JWT_SECRET="$JWT" \
APP_CORS_ORIGINS="http://localhost:5173" \
SERVER_PORT=8099 \
java -jar "$JAR" > "$OUT/boot_app.log" 2>&1 &
APP_PID=$!

echo "== 3/6 Esperando /actuator/health =="
ok=0
for i in $(seq 1 60); do
  if curl -sf "http://127.0.0.1:8099/actuator/health" > "$OUT/health_body.json" 2>/dev/null; then ok=1; break; fi
  sleep 3
  if ! kill -0 "$APP_PID" 2>/dev/null; then echo "ERROR: la app termino"; tail -30 "$OUT/boot_app.log"; exit 1; fi
done
[ "$ok" -eq 1 ] || { echo "ERROR: health no respondio"; tail -30 "$OUT/boot_app.log"; exit 1; }

{
  echo "# $(date -u +%Y-%m-%dT%H:%M:%SZ)"
  echo "# GET /actuator/health"
  curl -sS -D - -o /dev/null "http://127.0.0.1:8099/actuator/health" | sed 's/\r$//'
  echo
  echo "# body"
  cat "$OUT/health_body.json"
  echo
  echo "# headers de seguridad en un endpoint de auth"
  curl -sS -D - -o /dev/null -X POST "http://127.0.0.1:8099/api/v1/auth/login" \
    -H 'Content-Type: application/json' -d '{"email":"noexiste@example.test","password":"x"}' | sed 's/\r$//'
} > "$OUT/health_headers.txt"

echo "== 4/6 Capturando Flyway en arranque =="
grep -E "Flyway|Migrating|Successfully applied|Started ActivaAppApplication|Tomcat started" "$OUT/boot_app.log" \
  > "$OUT/boot_flyway.txt" || true

echo "== 5/6 Dump del esquema en caliente =="
docker exec "$MYSQL_C" mysqldump -uroot -p"$ROOT_PASS" --no-data --compact --skip-dump-date activaapp \
  > "$OUT/schema_runtime.sql"

normalize() {
  sed -E -e '/^--/d' -e '/^\/\*!/d' -e '/^SET /d' -e '/^DELIMITER /d' \
    -e 's/ AUTO_INCREMENT=[0-9]+//g' -e 's/\/\*!5001[0-9] [^*]*\*\///g' \
    -e 's/[[:space:]]+$//' -e '/^$/d' "$1"
}
normalize "$OUT/schema.sql" > "$OUT/.schema_migr.norm"
normalize "$OUT/schema_runtime.sql" > "$OUT/.schema_runtime.norm"
if diff -u "$OUT/.schema_migr.norm" "$OUT/.schema_runtime.norm" > "$OUT/schema_runtime.diff"; then
  echo "OK: esquema en caliente == esquema de migraciones" | tee "$OUT/schema_runtime_result.txt"
else
  echo "DIFERENCIAS (ver schema_runtime.diff)" | tee "$OUT/schema_runtime_result.txt"
  head -40 "$OUT/schema_runtime.diff"
fi

echo "== 6/6 Migraciones registradas en runtime =="
docker exec "$MYSQL_C" mysql -uroot -p"$ROOT_PASS" -N -B activaapp \
  -e "SELECT installed_rank, version, description, success FROM flyway_schema_history ORDER BY installed_rank" \
  > "$OUT/flyway_history_runtime.txt"

echo "Evidencias en $OUT"
