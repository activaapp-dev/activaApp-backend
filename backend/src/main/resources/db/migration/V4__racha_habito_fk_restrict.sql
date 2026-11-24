-- ===========================================================================
-- ActivaApp MVP - B6: racha por hábito con conservación histórica
-- Forward-only. Compatible con MySQL 8 y H2 MODE=MySQL.
-- Alinea la tabla `rachas` con la relación 1:1 de RACHA_HABITO del MCBD.
-- ===========================================================================

ALTER TABLE rachas ADD COLUMN habito_id BIGINT NULL;

CREATE UNIQUE INDEX uq_racha_habito ON rachas (habito_id);

ALTER TABLE rachas ADD CONSTRAINT fk_racha_habito
  FOREIGN KEY (habito_id) REFERENCES habitos (id) ON DELETE RESTRICT;
