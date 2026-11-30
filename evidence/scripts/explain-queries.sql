-- ===========================================================================
-- ActivaApp - Consultas criticas para evidencia 6.6 (volumen representativo)
-- Ejecutar DESPUES de scripts/seed.sql sobre la base de pruebas.
-- Guardar la salida completa como evidence/explain.txt
-- ===========================================================================

-- ---------------------------------------------------------------------------
-- 1) Historico mensual de cumplimiento de un estudiante (6 meses)
--    Ruta: registros_habito por usuario_id + rango de fechas
-- ---------------------------------------------------------------------------
EXPLAIN ANALYZE
SELECT DATE_FORMAT(r.fecha, '%Y-%m') AS mes,
       COUNT(*) AS total,
       SUM(CASE WHEN r.cumplido THEN 1 ELSE 0 END) AS cumplidos
FROM registros_habito r
WHERE r.usuario_id = 1
  AND r.fecha >= DATE_SUB(CURDATE(), INTERVAL 6 MONTH)
GROUP BY mes
ORDER BY mes;

-- ---------------------------------------------------------------------------
-- 2) Habitos activos del estudiante con su programacion vigente
-- ---------------------------------------------------------------------------
EXPLAIN ANALYZE
SELECT h.id, h.nombre, h.frecuencia, p.vigente_desde, p.vigente_hasta
FROM habitos h
LEFT JOIN habito_programaciones p
       ON p.habito_id = h.id
      AND p.vigente_hasta IS NULL
WHERE h.usuario_id = 1
  AND h.activo = TRUE
  AND h.eliminado_en IS NULL
ORDER BY h.nombre;

-- ---------------------------------------------------------------------------
-- 3) Deteccion de nombre de habito duplicado (indice normalizado)
-- ---------------------------------------------------------------------------
EXPLAIN ANALYZE
SELECT h.id, h.nombre
FROM habitos h
WHERE h.usuario_id = 1
  AND h.nombre_normalizado = LOWER(TRIM('Habito 001'))
  AND h.eliminado_en IS NULL;

-- ---------------------------------------------------------------------------
-- 4) Recordatorios activos cuya hora ya paso hoy (candidatos a envio)
-- ---------------------------------------------------------------------------
EXPLAIN ANALYZE
SELECT r.id, r.usuario_id, r.hora, r.dias_semana
FROM recordatorios r
WHERE r.activo = TRUE
  AND r.hora <= CURTIME()
ORDER BY r.hora
LIMIT 200;

-- ---------------------------------------------------------------------------
-- 5) Control de limite diario de notificaciones por usuario
-- ---------------------------------------------------------------------------
EXPLAIN ANALYZE
SELECT usuario_id, COUNT(*) AS enviadas_hoy
FROM notificaciones_enviadas
WHERE enviada_en >= CURDATE()
  AND estado = 'ENVIADA'
GROUP BY usuario_id
HAVING enviadas_hoy >= 5;

-- ---------------------------------------------------------------------------
-- 6) Racha vigente del estudiante
-- ---------------------------------------------------------------------------
EXPLAIN ANALYZE
SELECT r.usuario_id, r.habito_id, r.dias_consecutivos, r.record_historico,
       r.ultima_fecha_cumplimiento
FROM rachas r
WHERE r.usuario_id = 1;

-- ---------------------------------------------------------------------------
-- 7) Estadisticas globales del dataset (contexto de la prueba)
-- ---------------------------------------------------------------------------
SELECT 'usuarios' AS tabla, COUNT(*) AS filas FROM usuarios
UNION ALL SELECT 'habitos', COUNT(*) FROM habitos
UNION ALL SELECT 'registros_habito', COUNT(*) FROM registros_habito
UNION ALL SELECT 'recordatorios', COUNT(*) FROM recordatorios
UNION ALL SELECT 'notificaciones_enviadas', COUNT(*) FROM notificaciones_enviadas;

SELECT table_name AS tabla,
       ROUND((data_length + index_length) / 1024 / 1024, 2) AS mb
FROM information_schema.tables
WHERE table_schema = DATABASE() AND table_type = 'BASE TABLE'
ORDER BY (data_length + index_length) DESC;
