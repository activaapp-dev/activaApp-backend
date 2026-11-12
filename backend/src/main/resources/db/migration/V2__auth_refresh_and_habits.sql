-- ===========================================================================
-- ActivaApp MVP - F0/F1 base: refresh tokens y ajustes de módulos
-- Forward-only. Compatible con MySQL 8 y H2 MODE=MySQL.
-- ===========================================================================

CREATE TABLE refresh_tokens (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  usuario_id BIGINT NOT NULL,
  token_hash VARCHAR(128) NOT NULL,
  expira_en TIMESTAMP NOT NULL,
  revocado BOOLEAN NOT NULL DEFAULT FALSE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uq_refresh_token_hash UNIQUE (token_hash),
  CONSTRAINT fk_refresh_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE
);

CREATE INDEX idx_refresh_usuario ON refresh_tokens (usuario_id);

ALTER TABLE habitos ADD COLUMN nombre_normalizado VARCHAR(120) NULL;

UPDATE habitos
SET nombre_normalizado = LOWER(TRIM(nombre))
WHERE nombre_normalizado IS NULL;

CREATE INDEX idx_habitos_usuario_norm ON habitos (usuario_id, nombre_normalizado);
CREATE INDEX idx_habitos_usuario_eliminado ON habitos (usuario_id, activo, eliminado_en);

ALTER TABLE recordatorios ADD COLUMN mensaje VARCHAR(140) NULL;

UPDATE recordatorios
SET mensaje = 'Recordatorio de hábito'
WHERE mensaje IS NULL;

ALTER TABLE recordatorios ADD COLUMN updated_at TIMESTAMP NULL;

CREATE INDEX idx_recordatorios_usuario ON recordatorios (usuario_id, activo);

ALTER TABLE preferencias_notificacion ADD COLUMN updated_at TIMESTAMP NULL;

ALTER TABLE notificaciones_enviadas ADD COLUMN estado VARCHAR(20) NOT NULL DEFAULT 'ENVIADA';
ALTER TABLE notificaciones_enviadas ADD COLUMN motivo VARCHAR(40) NULL;

ALTER TABLE push_subscriptions ADD COLUMN activa BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE push_subscriptions ADD COLUMN updated_at TIMESTAMP NULL;

CREATE UNIQUE INDEX uq_push_endpoint ON push_subscriptions (endpoint);

CREATE TABLE favoritos (
  usuario_id BIGINT NOT NULL,
  contenido_id CHAR(24) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (usuario_id, contenido_id),
  CONSTRAINT fk_favorito_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE
);

CREATE INDEX idx_favoritos_usuario ON favoritos (usuario_id, created_at);
