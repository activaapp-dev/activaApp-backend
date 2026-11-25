-- ===========================================================================
-- ActivaApp MVP - A-1: conservar programacion historica al eliminar habitos
-- Forward-only. Compatible con MySQL 8 y H2 MODE=MySQL.
-- La FK de habito_programaciones pasa a ON DELETE RESTRICT para impedir el
-- borrado fisico accidental del historial de programacion. La eliminacion de
-- habitos se resuelve por desactivacion logica (activo = FALSE, eliminado_en).
-- ===========================================================================

ALTER TABLE habito_programaciones DROP FOREIGN KEY fk_programacion_habito;
ALTER TABLE habito_programaciones ADD CONSTRAINT fk_programacion_habito
  FOREIGN KEY (habito_id) REFERENCES habitos (id) ON DELETE RESTRICT;
