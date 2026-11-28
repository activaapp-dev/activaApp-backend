-- ===========================================================================
-- ActivaApp MVP - V3: preferencias de notificación por hábito
-- Forward-only. Compatible con MySQL 8 y H2 MODE=MySQL.
-- Crea la tabla `preferencias_habito_notificacion` (interruptor por hábito).
-- ===========================================================================

CREATE TABLE preferencias_habito_notificacion (
  habito_id BIGINT NOT NULL,
  usuario_id BIGINT NOT NULL,
  activa BOOLEAN NOT NULL DEFAULT TRUE,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (habito_id),
  CONSTRAINT fk_pref_habito_habito FOREIGN KEY (habito_id) REFERENCES habitos (id) ON DELETE RESTRICT,
  CONSTRAINT fk_pref_habito_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE
);

CREATE INDEX idx_pref_habito_usuario ON preferencias_habito_notificacion (usuario_id, activa);
