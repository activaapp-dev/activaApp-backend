CREATE TABLE contenido_visto (
  usuario_id BIGINT NOT NULL,
  contenido_id VARCHAR(24) NOT NULL,
  visto_en TIMESTAMP NULL,
  favorito BOOLEAN NOT NULL DEFAULT FALSE,
  favorito_en TIMESTAMP NULL,
  PRIMARY KEY (usuario_id, contenido_id),
  CONSTRAINT fk_contenido_visto_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE
);

CREATE INDEX idx_contenido_visto_usuario_visto ON contenido_visto (usuario_id, visto_en);
CREATE INDEX idx_contenido_visto_usuario_favorito ON contenido_visto (usuario_id, favorito);
