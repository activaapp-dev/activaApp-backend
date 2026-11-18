-- ===========================================================================
-- ActivaApp MVP - A-1: conservar historial al eliminar hábitos
-- Forward-only. Compatible con MySQL 8 y H2 MODE=MySQL.
-- Las FKs de hábito, registro y recordatorio pasan a ON DELETE RESTRICT para
-- impedir el borrado físico accidental de datos históricos. La eliminación de
-- hábitos se resuelve por desactivación lógica (activo = FALSE, eliminado_en).
-- ===========================================================================

ALTER TABLE habitos DROP FOREIGN KEY fk_habito_usuario;
ALTER TABLE habitos ADD CONSTRAINT fk_habito_usuario
  FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE RESTRICT;

ALTER TABLE registros_habito DROP FOREIGN KEY fk_registro_habito;
ALTER TABLE registros_habito ADD CONSTRAINT fk_registro_habito
  FOREIGN KEY (habito_id) REFERENCES habitos (id) ON DELETE RESTRICT;

ALTER TABLE recordatorios DROP FOREIGN KEY fk_recordatorio_habito;
ALTER TABLE recordatorios ADD CONSTRAINT fk_recordatorio_habito
  FOREIGN KEY (habito_id) REFERENCES habitos (id) ON DELETE RESTRICT;
