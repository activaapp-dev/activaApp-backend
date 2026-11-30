#!/usr/bin/env bash
# ---------------------------------------------------------------------------
# Ejecuta TODA la evidencia posible sobre un MySQL 8 real, sin tocar el repo.
# Genera: migraciones V1..V2 -> seed -> conteos -> migracion V3..V4 -> conteos
#         -> diff de conteos -> dump de esquema -> diagrama ER -> EXPLAIN ANALYZE
#
# Uso: ./run-evidence.sh [ruta/db/migration]
# ---------------------------------------------------------------------------
set -euo pipefail

MIG_DIR="${1:-../activaApp-backend/backend/src/main/resources/db/migration}"
MIG_DIR="$(cd "$MIG_DIR" && pwd)"
OUT="$(cd "$(dirname "$0")/.." && pwd)/evidence"
DB_C="activaapp-evidence-db"
NET="activaapp-evidence-net"
DB="activaapp"
ROOT_PASS="$(openssl rand -hex 16)"
FLYWAY_IMG="flyway/flyway:10"
MYSQL_IMG="mysql:8.0"

mkdir -p "$OUT"
cleanup() {
  docker rm -f "$DB_C" >/dev/null 2>&1 || true
  docker network rm "$NET" >/dev/null 2>&1 || true
}
trap cleanup EXIT

q() { docker exec "$DB_C" mysql -uroot -p"$ROOT_PASS" -N -B "$DB" "$@"; }
flyway() {
  local target="$1"; shift
  local args=( -url="jdbc:mysql://${DB_C}:3306/${DB}?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC"
               -user=root -password="$ROOT_PASS" -connectRetries=60
               -locations=filesystem:/flyway/sql )
  [ -n "$target" ] && args+=( -target="$target" )
  docker run --rm --network "$NET" -v "${MIG_DIR}:/flyway/sql:ro" "$FLYWAY_IMG" "${args[@]}" "$@"
}

echo "== 1/9 MySQL 8 =="
docker network create "$NET" >/dev/null
docker run -d --name "$DB_C" --network "$NET" \
  -e MYSQL_ROOT_PASSWORD="$ROOT_PASS" -e MYSQL_DATABASE="$DB" \
  "$MYSQL_IMG" --character-set-server=utf8mb4 --collation-server=utf8mb4_0900_ai_ci >/dev/null
for i in $(seq 1 60); do
  docker exec "$DB_C" mysqladmin ping -h 127.0.0.1 -uroot -p"$ROOT_PASS" --silent >/dev/null 2>&1 && break
  sleep 2; [ "$i" -eq 60 ] && { echo "ERROR: MySQL no respondio"; exit 1; }
done

{
  echo "# fecha: $(date -u +%Y-%m-%dT%H:%M:%SZ)"
  echo "# mysql: $(docker exec "$DB_C" mysql -N -B -uroot -p"$ROOT_PASS" -e 'SELECT VERSION()')"
  echo "# flyway: $FLYWAY_IMG"
  echo "# migraciones: $(ls "$MIG_DIR" | tr '\n' ' ')"
} > "$OUT/meta.txt"
cat "$OUT/meta.txt"

echo "== 2/9 Migraciones hasta V2 (estado 'antes') =="
flyway 2 migrate | tee "$OUT/flyway_migrate_v2.txt"
q -e "SELECT installed_rank, version, description, success, installed_on FROM flyway_schema_history ORDER BY installed_rank" \
  > "$OUT/flyway_history_before.txt"

echo "== 3/9 Cargando dataset representativo =="
docker exec -i "$DB_C" mysql -uroot -p"$ROOT_PASS" "$DB" < "$(dirname "$0")/seed.sql" \
  > "$OUT/seed_summary.txt"

echo "== 4/9 Conteos ANTES de migrar =="
counts() {
  # Digest sobre las columnas existentes ANTES de migrar (columnas nuevas no
  # alteran el digest; CHECKSUM TABLE si cambiaria por el ALTER).
  local colfile="$OUT/.columns_before.txt"
  if [ ! -f "$colfile" ]; then
    q -e "SELECT table_name, GROUP_CONCAT(column_name ORDER BY ordinal_position)
          FROM information_schema.columns
          WHERE table_schema='$DB' AND table_name<>'flyway_schema_history'
          GROUP BY table_name ORDER BY table_name" > "$colfile"
  fi
  echo "# tabla|filas|digest(cols originales)"
  while IFS=$'\t' read -r t c; do
    rows=$(q -e "SELECT COUNT(*) FROM \`$t\`")
    list=$(printf '%s' "$c" | sed 's/,/`,`/g; s/^/`/; s/$/`/')
    digest=$(q -e "SELECT IFNULL(SUM(CRC32(CONCAT_WS(0x1f, $list))), 0) FROM \`$t\`")
    printf '%s|%s|%s\n' "$t" "$rows" "$digest"
  done < "$colfile"
}
counts > "$OUT/counts_before.txt"

echo "== 5/9 Migracion V3..V4 (estado 'despues') =="
flyway "" migrate | tee "$OUT/flyway_migrate_final.txt"
q -e "SELECT installed_rank, version, description, success, installed_on FROM flyway_schema_history ORDER BY installed_rank" \
  > "$OUT/flyway_history_after.txt"

echo "== 6/9 Conteos DESPUES + diff =="
counts > "$OUT/counts_after.txt"
if diff -u "$OUT/counts_before.txt" "$OUT/counts_after.txt" > "$OUT/counts.diff"; then
  echo "OK: 0 filas perdidas y digest de contenido identico" | tee "$OUT/counts_result.txt"
else
  echo "ATENCION: hay diferencias" | tee "$OUT/counts_result.txt"
  cat "$OUT/counts.diff"
fi

echo "== 7/9 Dump de esquema y tamano de tablas =="
docker exec "$DB_C" mysqldump -uroot -p"$ROOT_PASS" --no-data --compact --skip-dump-date "$DB" \
  > "$OUT/schema.sql"
{
  printf '# tabla\tfilas_exactas\tMB\n'
  q -e "SELECT table_name FROM information_schema.tables WHERE table_schema='$DB' AND table_type='BASE TABLE' ORDER BY table_name" \
  | while read -r t; do
      q -e "ANALYZE TABLE \`$t\`" >/dev/null
      n=$(q -e "SELECT COUNT(*) FROM \`$t\`")
      mb=$(q -e "SELECT ROUND((data_length+index_length)/1024/1024,2) FROM information_schema.tables WHERE table_schema='$DB' AND table_name='$t'")
      printf '%s\t%s\t%s\n' "$t" "$n" "$mb"
    done
} > "$OUT/tables_size.tsv"

echo "== 8/9 Diagrama ER desde information_schema =="
q -e "SELECT table_name, column_name, column_type, is_nullable, column_key, extra FROM information_schema.columns WHERE table_schema='$DB' AND table_name<>'flyway_schema_history' ORDER BY table_name, ordinal_position" > "$OUT/.cols.tsv"
q -e "SELECT table_name, column_name, referenced_table_name FROM information_schema.key_column_usage WHERE table_schema='$DB' AND referenced_table_name IS NOT NULL AND table_name<>'flyway_schema_history' ORDER BY table_name, column_name" > "$OUT/.fks.tsv"

python3 - "$OUT" <<'PY'
import sys, collections, pathlib
out = pathlib.Path(sys.argv[1])
cols = collections.OrderedDict()
for line in (out/'.cols.tsv').read_text().splitlines():
    t, c, ty, nul, key, extra = line.split('\t')
    cols.setdefault(t, []).append((c, ty, nul, key, extra))
fks = collections.defaultdict(list)
for line in (out/'.fks.tsv').read_text().splitlines():
    t, c, ref = line.split('\t')
    fks[t].append((c, ref))

lines = ["erDiagram"]
for t, cs in cols.items():
    pk = [c for c,_,_,k,_ in cs if k == 'PRI']
    uk = [c for c,_,_,k,_ in cs if k == 'UNI']
    lines.append(f"  {t} {{")
    for c, ty, nul, key, extra in cs:
        marks = []
        if key == 'PRI': marks.append('PK')
        elif key == 'UNI': marks.append('UK')
        if extra and 'auto_increment' in extra: marks.append('AI')
        tname = ty.split('(')[0].replace(' ', '_')
        lines.append(f"    {tname} {c} {' '.join(marks)}".rstrip())
    lines.append("  }")
for t in cols:
    for c, ref in fks.get(t, []):
        lines.append(f'  {ref} ||--o{{ {t} : "{c}"')
(out/'er_diagram.mermaid').write_text("\n".join(lines) + "\n")
print(f"ER: {len(cols)} tablas, {sum(len(v) for v in fks.values())} FKs")
PY

echo "== 9/9 EXPLAIN ANALYZE de consultas criticas =="
docker exec -i "$DB_C" mysql -uroot -p"$ROOT_PASS" --table "$DB" \
  < "$(dirname "$0")/explain-queries.sql" > "$OUT/explain.txt"

echo
echo "Evidencias generadas en: $OUT"
ls -1 "$OUT"
