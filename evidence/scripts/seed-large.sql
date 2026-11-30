-- ===========================================================================
-- ActivaApp - Dataset ESCALADO para prueba de volumen y migracion
-- MySQL 8.0+ · base dedicada (activaapp_scale)
-- Idempotente (IDs explicitos + INSERT IGNORE).
--
-- Escala: @U usuarios -> 10 habitos/usuario -> 20 registros/habito
--         @U = 500  =>  500 usuarios, 5 000 habitos, 100 000 registros
-- ===========================================================================
SET NAMES utf8mb4;
SET SESSION cte_max_recursion_depth = 1000000;

SET @U := 500;
SET @H := @U * 10;
SET @R := @H * 20;

DROP TEMPORARY TABLE IF EXISTS nums;
CREATE TEMPORARY TABLE nums (n INT NOT NULL PRIMARY KEY);
INSERT INTO nums (n)
SELECT n FROM (
  WITH RECURSIVE seq (n) AS (
    SELECT 1 UNION ALL SELECT n + 1 FROM seq WHERE n < @R
  )
  SELECT n FROM seq
) AS s;

INSERT IGNORE INTO usuarios
  (id, nombre_completo, email, password_hash, rol, estado, intentos_fallidos, bloqueado_hasta, created_at, updated_at)
SELECT n, CONCAT('Estudiante ', LPAD(n, 4, '0')), CONCAT('estudiante', n, '@activaapp.test'),
       '$2a$12$iBUzmv5unWLCihAnJhK/JeyA2FShnXYINrnvySDFjJTNYd.3EMtiC',
       'ESTUDIANTE', 'ACTIVO', 0, NULL, NOW() - INTERVAL (n % 30) DAY, NOW()
FROM nums WHERE n <= @U;

INSERT IGNORE INTO habitos
  (id, usuario_id, nombre, nombre_normalizado, categoria, frecuencia, dias_semana, duracion_dias, activo, created_at, updated_at, eliminado_en)
SELECT n, ((n - 1) DIV 10) + 1, CONCAT('Habito ', LPAD(n, 5, '0')),
       LOWER(CONCAT('habito ', LPAD(n, 5, '0'))),
       ELT(((n - 1) MOD 5) + 1, 'SALUD', 'ESTUDIO', 'BIENESTAR', 'PRODUCTIVIDAD', 'SOCIAL'),
       ELT(((n - 1) MOD 3) + 1, 'DIARIA', 'SEMANAL', 'PERSONALIZADA'),
       ELT(((n - 1) MOD 3) + 1, '1,2,3,4,5,6,7', '1,3,5', '2,4,6'),
       30 + ((n - 1) MOD 60), TRUE, NOW() - INTERVAL (((n - 1) MOD 90) + 1) DAY, NOW(), NULL
FROM nums WHERE n <= @H;

INSERT IGNORE INTO habito_programaciones (id, habito_id, frecuencia, dias_semana, vigente_desde, vigente_hasta)
SELECT n, n, ELT(((n - 1) MOD 3) + 1, 'DIARIA', 'SEMANAL', 'PERSONALIZADA'),
       ELT(((n - 1) MOD 3) + 1, '1,2,3,4,5,6,7', '1,3,5', '2,4,6'),
       CURDATE() - INTERVAL (((n - 1) MOD 90) + 1) DAY, NULL
FROM nums WHERE n <= @H;

INSERT IGNORE INTO registros_habito (id, habito_id, usuario_id, fecha, cumplido, registrado_en)
SELECT n, ((n - 1) DIV 20) + 1, (((n - 1) DIV 20) DIV 10) + 1,
       CURDATE() - INTERVAL ((n - 1) MOD 20) DAY, (n MOD 7) <> 0,
       NOW() - INTERVAL ((n - 1) MOD 20) DAY
FROM nums WHERE n <= @R;

INSERT IGNORE INTO recordatorios
  (id, habito_id, usuario_id, hora, dias_semana, activo, mensaje, created_at, updated_at)
SELECT n, n, ((n - 1) DIV 10) + 1, SEC_TO_TIME((6 + (n MOD 12)) * 3600),
       ELT(((n - 1) MOD 3) + 1, '1,2,3,4,5,6,7', '1,3,5', '2,4,6'),
       (n MOD 4) <> 0, CONCAT('Recordatorio ', LPAD(n, 5, '0')), NOW(), NOW()
FROM nums WHERE n <= @H;

INSERT IGNORE INTO preferencias_notificacion (id, usuario_id, notificaciones_activas, limite_diario, updated_at)
SELECT n, n, (n MOD 5) <> 0, 1 + (n MOD 10), NOW()
FROM nums WHERE n <= @U;

INSERT IGNORE INTO notificaciones_enviadas
  (id, usuario_id, recordatorio_id, tipo, enviada_en, detalle, estado, motivo)
SELECT n, ((n - 1) DIV 10) + 1, ((n - 1) DIV 10) * 10 + ((n - 1) MOD 10) + 1, 'RECORDATORIO',
       NOW() - INTERVAL ((n - 1) MOD 15) DAY, CONCAT('Detalle ', n),
       ELT(((n - 1) MOD 3) + 1, 'ENVIADA', 'ENVIADA', 'OMITIDA'),
       ELT(((n - 1) MOD 3) + 1, NULL, NULL, 'LIMITE_DIARIO')
FROM nums WHERE n <= @U * 10;

INSERT IGNORE INTO push_subscriptions (id, usuario_id, endpoint, p256dh, auth, created_at, activa, updated_at)
SELECT n, n, CONCAT('https://fcm.googleapis.com/fcm/send/scale-', LPAD(n, 5, '0')),
       REPEAT('B', 87), REPEAT('a', 22), NOW(), TRUE, NOW()
FROM nums WHERE n <= @U;

INSERT IGNORE INTO periodos_academicos (id, usuario_id, titulo, tipo, fecha_inicio, fecha_fin, created_at)
SELECT n, ((n - 1) DIV 2) + 1, CONCAT('Periodo ', LPAD(n, 5, '0')),
       ELT(((n - 1) MOD 2) + 1, 'SEMESTRE', 'VACACIONES'),
       CURDATE() - INTERVAL (60 + (n MOD 30)) DAY, CURDATE() + INTERVAL (60 - (n MOD 30)) DAY, NOW()
FROM nums WHERE n <= @U * 2;

SET @has_racha_habito := (
  SELECT COUNT(*) FROM information_schema.columns
  WHERE table_schema = DATABASE() AND table_name = 'rachas' AND column_name = 'habito_id'
);
SET @sql_rachas := IF(@has_racha_habito > 0,
  'INSERT IGNORE INTO rachas (id, usuario_id, habito_id, dias_consecutivos, record_historico, ultima_fecha_cumplimiento, protegida_hasta, actualizada_en)
   SELECT n, n, (n - 1) * 10 + 1, n MOD 40, 40 + (n MOD 60), CURDATE() - INTERVAL (n MOD 5) DAY, CURDATE() + INTERVAL (n MOD 10) DAY, NOW()
   FROM nums WHERE n <= @U',
  'INSERT IGNORE INTO rachas (id, usuario_id, dias_consecutivos, record_historico, ultima_fecha_cumplimiento, protegida_hasta, actualizada_en)
   SELECT n, n, n MOD 40, 40 + (n MOD 60), CURDATE() - INTERVAL (n MOD 5) DAY, CURDATE() + INTERVAL (n MOD 10) DAY, NOW()
   FROM nums WHERE n <= @U');
PREPARE stmt_rachas FROM @sql_rachas;
EXECUTE stmt_rachas;
DEALLOCATE PREPARE stmt_rachas;

INSERT IGNORE INTO favoritos (usuario_id, contenido_id, created_at)
SELECT ((n - 1) DIV 2) + 1, LPAD(HEX(n), 24, '0'), NOW() - INTERVAL (n MOD 30) DAY
FROM nums WHERE n <= @U * 2;

SELECT 'usuarios' AS tabla, COUNT(*) AS filas FROM usuarios
UNION ALL SELECT 'habitos', COUNT(*) FROM habitos
UNION ALL SELECT 'registros_habito', COUNT(*) FROM registros_habito
UNION ALL SELECT 'recordatorios', COUNT(*) FROM recordatorios
UNION ALL SELECT 'notificaciones_enviadas', COUNT(*) FROM notificaciones_enviadas
UNION ALL SELECT 'TOTAL', (SELECT COUNT(*) FROM usuarios) + (SELECT COUNT(*) FROM habitos)
     + (SELECT COUNT(*) FROM registros_habito) + (SELECT COUNT(*) FROM recordatorios)
     + (SELECT COUNT(*) FROM notificaciones_enviadas);
