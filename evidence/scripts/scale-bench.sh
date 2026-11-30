#!/usr/bin/env bash
# ---------------------------------------------------------------------------
# Evidencia 6.6 (escala) y 6.7 (migracion a volumen):
#   1. Migra hasta V2 en MySQL 8 limpio
#   2. Carga 500 usuarios / 5 000 habitos / 100 000 registros
#   3. Conteos + digest, cronometra la migracion a V4, conteos + diff
#   4. Arranca el backend real y mide latencia de /api/v1/auth/login con k6
#
# Uso: ./scale-bench.sh [jar] [migraciones] [vus] [duracion]
# ---------------------------------------------------------------------------
set -euo pipefail

JAR="${1:-../build/backend/target/activaapp-backend-0.1.0.jar}"
MIG_DIR="$(cd "${2:-../activaApp-backend/backend/src/main/resources/db/migration}" && pwd)"
VUS="${3:-20}"
DURATION="${4:-30s}"

HERE="$(cd "$(dirname "$0")" && pwd)"
OUT="$(cd "$HERE/.." && pwd)/evidence"
JAR="$(cd "$(dirname "$JAR")" && pwd)/$(basename "$JAR")"

MYSQL_C="activaapp-scale-mysql"
MONGO_C="activaapp-scale-mongo"
NET="activaapp-scale-net"
DB="activaapp"
MYSQL_PORT=13308
MONGO_PORT=17019
APP_PORT=8098
ROOT_PASS="$(openssl rand -hex 16)"
JWT="$(openssl rand -base64 48 | tr -d '\n')"
APP_PID=""

mkdir -p "$OUT"
cleanup() {
  [ -n "$APP_PID" ] && kill "$APP_PID" >/dev/null 2>&1 || true
  docker rm -f "$MYSQL_C" "$MONGO_C" >/dev/null 2>&1 || true
  docker network rm "$NET" >/dev/null 2>&1 || true
}
trap cleanup EXIT

q() { docker exec "$MYSQL_C" mysql -uroot -p"$ROOT_PASS" -N -B "$DB" "$@"; }
flyway() {
  local target="$1"; shift
  local args=( -url="jdbc:mysql://${MYSQL_C}:3306/${DB}?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC"
               -user=root -password="$ROOT_PASS" -connectRetries=60 -locations=filesystem:/flyway/sql )
  [ -n "$target" ] && args+=( -target="$target" )
  docker run --rm --network "$NET" -v "${MIG_DIR}:/flyway/sql:ro" flyway/flyway:10 "${args[@]}" "$@"
}

echo "== 1/7 Infraestructura =="
docker network create "$NET" >/dev/null
docker run -d --name "$MYSQL_C" --network "$NET" \
  -e MYSQL_ROOT_PASSWORD="$ROOT_PASS" -e MYSQL_DATABASE="$DB" \
  mysql:8.0 --character-set-server=utf8mb4 --collation-server=utf8mb4_0900_ai_ci >/dev/null
for i in $(seq 1 60); do
  docker exec "$MYSQL_C" mysqladmin ping -h 127.0.0.1 -uroot -p"$ROOT_PASS" --silent >/dev/null 2>&1 && break
  sleep 2; [ "$i" -eq 60 ] && { echo "ERROR: MySQL no respondio"; exit 1; }
done

echo "== 2/7 Migraciones hasta V2 =="
flyway 2 migrate > "$OUT/scale_flyway_v2.txt"

echo "== 3/7 Dataset escalado (100k registros) =="
start=$(date +%s)
docker exec -i "$MYSQL_C" mysql -uroot -p"$ROOT_PASS" "$DB" < "$HERE/seed-large.sql" \
  > "$OUT/scale_seed_summary.txt"
echo "seed: $(( $(date +%s) - start )) s" | tee "$OUT/scale_timings.txt"

counts() {
  local colfile="$OUT/.columns_scale.txt"
  if [ ! -f "$colfile" ]; then
    q -e "SELECT table_name, GROUP_CONCAT(column_name ORDER BY ordinal_position)
          FROM information_schema.columns
          WHERE table_schema='$DB' AND table_name<>'flyway_schema_history'
          GROUP BY table_name ORDER BY table_name" > "$colfile"
  fi
  echo "# tabla|filas|digest"
  while IFS=$'\t' read -r t c; do
    rows=$(q -e "SELECT COUNT(*) FROM \`$t\`")
    list=$(printf '%s' "$c" | sed 's/,/`,`/g; s/^/`/; s/$/`/')
    d=$(q -e "SELECT IFNULL(SUM(CRC32(CONCAT_WS(0x1f, $list))), 0) FROM \`$t\`")
    printf '%s|%s|%s\n' "$t" "$rows" "$d"
  done < "$colfile"
}
cp /dev/null "$OUT/.columns_scale.txt" 2>/dev/null || true
rm -f "$OUT/.columns_scale.txt"

echo "== 4/7 Conteos ANTES =="
t0=$(python3 -c 'import time;print(time.time())')
counts > "$OUT/scale_counts_before.txt"
t1=$(python3 -c 'import time;print(time.time())')
echo "digest_antes: $(python3 -c "print(f'{$t1-$t0:.2f}')") s" | tee -a "$OUT/scale_timings.txt"

echo "== 5/7 Migracion V3..V4 cronometrada =="
t0=$(python3 -c 'import time;print(time.time())')
flyway "" migrate > "$OUT/scale_flyway_final.txt"
t1=$(python3 -c 'import time;print(time.time())')
echo "migracion_v2_a_v4: $(python3 -c "print(f'{$t1-$t0:.2f}')") s" | tee -a "$OUT/scale_timings.txt"
q -e "SELECT installed_rank, version, description, success FROM flyway_schema_history ORDER BY installed_rank" \
  > "$OUT/scale_flyway_history.txt"

echo "== 6/7 Conteos DESPUES + diff =="
counts > "$OUT/scale_counts_after.txt"
if diff -u "$OUT/scale_counts_before.txt" "$OUT/scale_counts_after.txt" > "$OUT/scale_counts.diff"; then
  echo "OK: 0 filas perdidas y digest identico a 100k registros" | tee "$OUT/scale_counts_result.txt"
else
  echo "DIFERENCIAS" | tee "$OUT/scale_counts_result.txt"; cat "$OUT/scale_counts.diff"
fi

{
  echo "# EXPLAIN ANALYZE sobre dataset escalado (usuario_id=1, 20 habitos, 400 registros)"
  sed 's/usuarios\b/usuarios/' "$HERE/explain-queries.sql"
} > /tmp/explain-scale.sql
docker exec -i "$MYSQL_C" mysql -uroot -p"$ROOT_PASS" --table "$DB" < /tmp/explain-scale.sql \
  > "$OUT/scale_explain.txt"

echo "== 7/7 Arranque del backend + k6 (login) =="
docker run -d --name "$MONGO_C" -p "${MONGO_PORT}:27017" --network "$NET" \
  --network-alias mongo mongo:7.0 >/dev/null

SPRING_PROFILES_ACTIVE=prod \
SPRING_DATASOURCE_URL="jdbc:mysql://127.0.0.1:${MYSQL_PORT}/${DB}?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Bogota" \
SPRING_DATASOURCE_USERNAME=root \
SPRING_DATASOURCE_PASSWORD="$ROOT_PASS" \
SPRING_DATA_MONGODB_URI="mongodb://127.0.0.1:${MONGO_PORT}/${DB}" \
JWT_SECRET="$JWT" APP_CORS_ORIGINS="http://localhost:5173" SERVER_PORT="$APP_PORT" \
java -jar "$JAR" > "$OUT/scale_boot.log" 2>&1 &
APP_PID=$!

for i in $(seq 1 60); do
  curl -sf "http://127.0.0.1:${APP_PORT}/actuator/health" >/dev/null 2>&1 && break
  sleep 3
  kill -0 "$APP_PID" 2>/dev/null || { echo "ERROR: app termino"; tail -25 "$OUT/scale_boot.log"; exit 1; }
  [ "$i" -eq 60 ] && { echo "ERROR: health no respondio"; exit 1; }
done
echo "backend listo en ${APP_PORT}" | tee -a "$OUT/scale_timings.txt"
docker exec "$MONGO_C" true

docker run --rm --add-host host.docker.internal:host-gateway \
  -e BASE="http://host.docker.internal:${APP_PORT}" -e VUS="$VUS" -e DURATION="$DURATION" \
  -v "$HERE/k6:/scripts:ro" -v "$OUT:/out" \
  grafana/k6:latest run --summary-export=/out/k6_summary.json --quiet /scripts/login.js \
  > "$OUT/k6_stdout.txt" 2>&1 || true

python3 - "$OUT/k6_summary.json" "$OUT" <<'PY'
import json, sys, pathlib
src = pathlib.Path(sys.argv[1]); out = pathlib.Path(sys.argv[2])
if not src.exists():
    print("k6 no genero resumen"); raise SystemExit(0)
m = json.loads(src.read_text())["metrics"]
def v(name, key='p(95)'):
    mm = m.get(name)
    return mm["values"][key] if mm and key in mm["values"] else None
lines = [
 "# k6 — POST /api/v1/auth/login",
 f"http_reqs: {m['http_reqs']['values']['count']:.0f} (rate {m['http_reqs']['values']['rate']:.1f}/s)",
 f"http_req_failed: {m['http_req_failed']['values']['rate']*100:.2f} %",
 f"duration avg: {v('http_req_duration','avg'):.1f} ms",
 f"duration p50: {v('http_req_duration','p(50)'):.1f} ms",
 f"duration p95: {v('http_req_duration','p(95)'):.1f} ms",
 f"duration p99: {v('http_req_duration','p(99)'):.1f} ms",
 f"duration max: {v('http_req_duration','max'):.1f} ms",
]
(out/"k6_summary.txt").write_text("\n".join(lines) + "\n")
print("\n".join(lines))
PY

echo
echo "Evidencias: $OUT/scale_* $OUT/k6_*"
