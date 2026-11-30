# Plantilla — benchmark de volumen representativo

Ejecución real en `evidence/benchmark_result.txt`: health 1750 req/s (p95 19.96 ms)
y login 21 req/s (p95 991.80 ms), con 12 351 filas y 7 planes en `activaapp_db`.
Esta plantilla se conserva como referencia.

## Procedimiento

```bash
# 1) Cargar dataset ampliado en una base de prueba
mysql -u activaapp_migrator -p activaapp_db < scripts/seed-large.sql

# 2) Verificar volumen real
mysql -u activaapp_app -p activaapp_db -e "
  SELECT COUNT(*) AS registros FROM registros_habito;
  SELECT table_name, table_rows FROM information_schema.tables
  WHERE table_schema='activaapp_db' ORDER BY table_name;"

# 3) Ejecutar benchmark (endpoints que existan)
wrk -t4 -c20 -d30s --latency http://localhost:8080/api/v1/actuator-health
# o scripts/scale-bench.sh / k6
```

Guardar la salida en `evidence/benchmark_result.txt` y la gráfica/captura en
`evidence/capturas/09-benchmark.png`.

## Datos a registrar

| Campo | Ejemplo |
|---|---|
| Fecha y commit | — |
| Filas totales y MB por tabla | `tables_size.tsv` |
| Concurrencia y duración | 20 conexiones, 30 s |
| Requests/s, p50, p95, p99, errores | — |
| Plan de ejecución durante la carga | `explain.txt` |
| Índices creados | `plantillas/indices.md` |

## Criterios de aceptación

- Volumen al menos del orden declarado como representativo y documentado.
- 0 errores 5xx; latencia p99 dentro del objetivo acordado por el equipo.
- Resultados reproducibles con el script commiteado.
