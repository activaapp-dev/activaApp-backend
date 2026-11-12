-- ===========================================================================
-- ActivaApp MVP - esquema relacional (MySQL 8 / H2 MODE=MySQL)
-- Migración forward-only. No editar una vez aplicada: crear V2...
-- ===========================================================================

CREATE TABLE usuarios (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nombre_completo VARCHAR(150) NOT NULL,
  email VARCHAR(255) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  rol VARCHAR(20) NOT NULL DEFAULT 'ESTUDIANTE',
  estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVO',
  intentos_fallidos INT NOT NULL DEFAULT 0,
  bloqueado_hasta TIMESTAMP NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uq_usuarios_email UNIQUE (email)
);

CREATE TABLE password_reset_tokens (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  usuario_id BIGINT NOT NULL,
  token_hash VARCHAR(128) NOT NULL,
  expira_en TIMESTAMP NOT NULL,
  usado BOOLEAN NOT NULL DEFAULT FALSE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uq_reset_token UNIQUE (token_hash),
  CONSTRAINT fk_reset_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE
);

CREATE TABLE habitos (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  usuario_id BIGINT NOT NULL,
  nombre VARCHAR(120) NOT NULL,
  categoria VARCHAR(30) NOT NULL,
  frecuencia VARCHAR(20) NOT NULL,
  dias_semana VARCHAR(20) NULL,
  duracion_dias INT NULL,
  activo BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  eliminado_en TIMESTAMP NULL,
  CONSTRAINT fk_habito_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE
);

CREATE INDEX idx_habitos_usuario ON habitos (usuario_id, activo);

CREATE TABLE habito_programaciones (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  habito_id BIGINT NOT NULL,
  frecuencia VARCHAR(20) NOT NULL,
  dias_semana VARCHAR(20) NULL,
  vigente_desde DATE NOT NULL,
  vigente_hasta DATE NULL,
  CONSTRAINT fk_programacion_habito FOREIGN KEY (habito_id) REFERENCES habitos (id) ON DELETE CASCADE
);

CREATE INDEX idx_programacion_habito ON habito_programaciones (habito_id, vigente_desde);

CREATE TABLE registros_habito (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  habito_id BIGINT NOT NULL,
  usuario_id BIGINT NOT NULL,
  fecha DATE NOT NULL,
  cumplido BOOLEAN NOT NULL DEFAULT TRUE,
  registrado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uq_registro_habito_fecha UNIQUE (habito_id, fecha),
  CONSTRAINT fk_registro_habito FOREIGN KEY (habito_id) REFERENCES habitos (id) ON DELETE CASCADE,
  CONSTRAINT fk_registro_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE
);

CREATE INDEX idx_registros_usuario_fecha ON registros_habito (usuario_id, fecha);

CREATE TABLE recordatorios (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  habito_id BIGINT NOT NULL,
  usuario_id BIGINT NOT NULL,
  hora TIME NOT NULL,
  dias_semana VARCHAR(20) NOT NULL,
  activo BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_recordatorio_habito FOREIGN KEY (habito_id) REFERENCES habitos (id) ON DELETE CASCADE,
  CONSTRAINT fk_recordatorio_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE
);

CREATE TABLE preferencias_notificacion (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  usuario_id BIGINT NOT NULL,
  notificaciones_activas BOOLEAN NOT NULL DEFAULT TRUE,
  limite_diario INT NOT NULL DEFAULT 5,
  CONSTRAINT uq_preferencia_usuario UNIQUE (usuario_id),
  CONSTRAINT fk_preferencia_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE
);

CREATE TABLE notificaciones_enviadas (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  usuario_id BIGINT NOT NULL,
  recordatorio_id BIGINT NULL,
  tipo VARCHAR(30) NOT NULL,
  enviada_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  detalle VARCHAR(255) NULL,
  CONSTRAINT fk_notif_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE,
  CONSTRAINT fk_notif_recordatorio FOREIGN KEY (recordatorio_id) REFERENCES recordatorios (id) ON DELETE SET NULL
);

CREATE INDEX idx_notif_usuario_fecha ON notificaciones_enviadas (usuario_id, enviada_en);

CREATE TABLE push_subscriptions (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  usuario_id BIGINT NOT NULL,
  endpoint VARCHAR(500) NOT NULL,
  p256dh VARCHAR(255) NOT NULL,
  auth VARCHAR(255) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_push_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE
);

CREATE INDEX idx_push_usuario ON push_subscriptions (usuario_id);

CREATE TABLE periodos_academicos (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  usuario_id BIGINT NOT NULL,
  titulo VARCHAR(120) NOT NULL,
  tipo VARCHAR(20) NOT NULL,
  fecha_inicio DATE NOT NULL,
  fecha_fin DATE NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_periodo_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE
);

CREATE INDEX idx_periodos_usuario ON periodos_academicos (usuario_id, fecha_inicio, fecha_fin);

CREATE TABLE rachas (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  usuario_id BIGINT NOT NULL,
  dias_consecutivos INT NOT NULL DEFAULT 0,
  record_historico INT NOT NULL DEFAULT 0,
  ultima_fecha_cumplimiento DATE NULL,
  protegida_hasta DATE NULL,
  actualizada_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uq_racha_usuario UNIQUE (usuario_id),
  CONSTRAINT fk_racha_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE
);
