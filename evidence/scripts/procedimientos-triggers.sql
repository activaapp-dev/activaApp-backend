-- ============================================================
-- Procedimientos almacenados y trigger de auditoría
-- Base: activaapp_db
-- Propósito: demostrar consulta multitabla vía procedimiento
--            y auditoría vía trigger (requisito 10).
-- ============================================================

USE activaapp_db;

-- Tabla de auditoría para usuarios
CREATE TABLE IF NOT EXISTS auditoria_usuarios (
  id BIGINT NOT NULL AUTO_INCREMENT,
  usuario_id BIGINT NOT NULL,
  campo VARCHAR(64) NOT NULL,
  valor_anterior VARCHAR(255) NULL,
  valor_nuevo VARCHAR(255) NULL,
  operacion VARCHAR(16) NOT NULL,
  registrado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id)
);

-- Trigger: auditar cambios de estado y de intentos fallidos
DROP TRIGGER IF EXISTS trg_usuarios_after_update;
DELIMITER //
CREATE TRIGGER trg_usuarios_after_update
AFTER UPDATE ON usuarios
FOR EACH ROW
BEGIN
  IF NOT (OLD.estado <=> NEW.estado) THEN
    INSERT INTO auditoria_usuarios (usuario_id, campo, valor_anterior, valor_nuevo, operacion)
    VALUES (NEW.id, 'estado', OLD.estado, NEW.estado, 'UPDATE');
  END IF;
  IF NOT (OLD.intentos_fallidos <=> NEW.intentos_fallidos) THEN
    INSERT INTO auditoria_usuarios (usuario_id, campo, valor_anterior, valor_nuevo, operacion)
    VALUES (NEW.id, 'intentos_fallidos', CAST(OLD.intentos_fallidos AS CHAR), CAST(NEW.intentos_fallidos AS CHAR), 'UPDATE');
  END IF;
END//
DELIMITER ;

-- Procedimiento: resumen de progreso (consulta multitabla)
DROP PROCEDURE IF EXISTS sp_resumen_progreso;
DELIMITER //
CREATE PROCEDURE sp_resumen_progreso(IN p_usuario_id BIGINT)
BEGIN
  SELECT
    u.id AS usuario_id,
    u.nombre_completo,
    u.email,
    COUNT(DISTINCT h.id) AS total_habitos,
    COUNT(DISTINCT CASE WHEN h.activo = 1 THEN h.id END) AS habitos_activos,
    COUNT(r.id) AS total_registros,
    COALESCE(SUM(r.cumplido), 0) AS registros_cumplidos
  FROM usuarios u
  LEFT JOIN habitos h ON h.usuario_id = u.id
  LEFT JOIN registros_habito r ON r.usuario_id = u.id
  WHERE u.id = p_usuario_id
  GROUP BY u.id, u.nombre_completo, u.email;
END//
DELIMITER ;

-- ============================================================
-- Pruebas
-- ============================================================

-- 1) Llamar al procedimiento (usuario 1)
CALL sp_resumen_progreso(1);

-- 2) Estado previo para verificar el trigger
SELECT id, estado, intentos_fallidos FROM usuarios WHERE id = 1;

-- 3) Disparar el trigger con un UPDATE
UPDATE usuarios SET estado = 'INACTIVO', intentos_fallidos = intentos_fallidos + 1 WHERE id = 1;

-- 4) Leer la auditoría generada por el trigger
SELECT id, usuario_id, campo, valor_anterior, valor_nuevo, operacion, registrado_en
FROM auditoria_usuarios ORDER BY id DESC LIMIT 10;

-- 5) Restaurar el estado original (el trigger vuelve a registrar el cambio)
UPDATE usuarios SET estado = 'ACTIVO', intentos_fallidos = intentos_fallidos - 1 WHERE id = 1;

SELECT id, estado, intentos_fallidos FROM usuarios WHERE id = 1;
