#!/usr/bin/env bash
# Benchmark end-to-end con WRK para ActivaApp
# Requisito: backend corriendo en http://localhost:8080
# Instalar: brew install wrk (mac) o apt-get install wrk (ubuntu)

set -euo pipefail

BASE_URL="${1:-http://localhost:8080}"
DURATION="${2:-30s}"
THREADS="${3:-10}"
CONNECTIONS="${4:-100}"

echo "========================================="
echo "Benchmark ActivaApp - 6.6 Volumen Representativo"
echo "========================================="
echo "URL: $BASE_URL"
echo "Duration: $DURATION"
echo "Threads: $THREADS"
echo "Connections: $CONNECTIONS"
echo ""

wrk -t"$THREADS" -c"$CONNECTIONS" -d"$DURATION" "$BASE_URL/api/v1/habitos"

echo ""
echo "---"

wrk -t"$THREADS" -c"$CONNECTIONS" -d"$DURATION" "$BASE_URL/api/v1/registros-habito"

echo ""
echo "---"

wrk -t"$THREADS" -c"$CONNECTIONS" -d"$DURATION" "$BASE_URL/api/v1/rachas"

echo ""
echo "---"

wrk -t"$THREADS" -c"$CONNECTIONS" -d"$DURATION" "$BASE_URL/api/v1/recordatorios"

echo ""
echo "Benchmark completado. Revisar explain.txt para análisis de consultas."