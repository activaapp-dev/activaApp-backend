package com.activaapp.recordatorio;

import com.activaapp.recordatorio.entity.EstadoNotificacion;
import com.activaapp.recordatorio.entity.MotivoNotificacion;
import com.activaapp.recordatorio.service.PuedeEnviarService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class PuedeEnviarServiceTest {

    @Autowired
    private PuedeEnviarService puedeEnviarService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Long usuarioId;
    private Long habitoId;
    private Long recordatorioId;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DELETE FROM notificaciones_enviadas");
        jdbcTemplate.update("DELETE FROM preferencias_habito_notificacion");
        jdbcTemplate.update("DELETE FROM preferencias_notificacion");
        jdbcTemplate.update("DELETE FROM recordatorios");
        jdbcTemplate.update("DELETE FROM habitos");
        jdbcTemplate.update("DELETE FROM usuarios");

        jdbcTemplate.update(
                "INSERT INTO usuarios (nombre_completo, email, password_hash, rol, estado, intentos_fallidos, created_at, updated_at) " +
                        "VALUES (?, ?, ?, 'ESTUDIANTE', 'ACTIVO', 0, NOW(), NOW())",
                "Ana Pérez", "ana@correo.com", "hash");
        usuarioId = jdbcTemplate.queryForObject(
                "SELECT MAX(id) FROM usuarios WHERE email = 'ana@correo.com'", Long.class);

        jdbcTemplate.update(
                "INSERT INTO habitos (usuario_id, nombre, nombre_normalizado, categoria, frecuencia, dias_semana, duracion_dias, activo, created_at, updated_at) " +
                        "VALUES (?, 'Caminar 20 min', 'caminar 20 min', 'ACTIVIDAD_FISICA', 'SEMANAL', '1,3,5', 30, TRUE, NOW(), NOW())",
                usuarioId);
        habitoId = jdbcTemplate.queryForObject(
                "SELECT MAX(id) FROM habitos WHERE usuario_id = ?", Long.class, usuarioId);

        jdbcTemplate.update(
                "INSERT INTO recordatorios (habito_id, usuario_id, mensaje, hora, dias_semana, activo, created_at, updated_at) " +
                        "VALUES (?, ?, 'Hora de caminar', '20:30:00', '1,2,3,4,5', TRUE, NOW(), NOW())",
                habitoId, usuarioId);
        recordatorioId = jdbcTemplate.queryForObject(
                "SELECT MAX(id) FROM recordatorios WHERE usuario_id = ?", Long.class, usuarioId);
    }

    @Test
    void puedeEnviarDevuelveTrueCuandoTodoEstaActivoYSinEnviadas() {
        PuedeEnviarService.EnvioDecision decision = puedeEnviarService.puedeEnviar(usuarioId, habitoId, recordatorioId);

        assertThat(decision.permitido()).isTrue();
        assertThat(decision.motivo()).isNull();
    }

    @Test
    void puedeEnviarDevuelveGlobalOffCuandoNotificacionesDesactivadas() {
        jdbcTemplate.update(
                "INSERT INTO preferencias_notificacion (usuario_id, notificaciones_activas, limite_diario, updated_at) " +
                        "VALUES (?, FALSE, 5, NOW())", usuarioId);

        PuedeEnviarService.EnvioDecision decision = puedeEnviarService.puedeEnviar(usuarioId, habitoId, recordatorioId);

        assertThat(decision.permitido()).isFalse();
        assertThat(decision.motivo()).isEqualTo(MotivoNotificacion.GLOBAL_OFF);
    }

    @Test
    void puedeEnviarDevuelveHabitoOffCuandoHábitoDesactivado() {
        jdbcTemplate.update(
                "INSERT INTO preferencias_notificacion (usuario_id, notificaciones_activas, limite_diario, updated_at) " +
                        "VALUES (?, TRUE, 5, NOW())", usuarioId);
        jdbcTemplate.update(
                "INSERT INTO preferencias_habito_notificacion (habito_id, usuario_id, activa, updated_at) " +
                        "VALUES (?, ?, FALSE, NOW())", habitoId, usuarioId);

        PuedeEnviarService.EnvioDecision decision = puedeEnviarService.puedeEnviar(usuarioId, habitoId, recordatorioId);

        assertThat(decision.permitido()).isFalse();
        assertThat(decision.motivo()).isEqualTo(MotivoNotificacion.HABITO_OFF);
    }

    @Test
    void puedeEnviarDevuelveLimiteCuandoSeAlcanzaElTopeDiario() {
        jdbcTemplate.update(
                "INSERT INTO preferencias_notificacion (usuario_id, notificaciones_activas, limite_diario, updated_at) " +
                        "VALUES (?, TRUE, 2, NOW())", usuarioId);

        LocalDateTime ahora = LocalDateTime.now();
        for (int i = 0; i < 2; i++) {
            jdbcTemplate.update(
                    "INSERT INTO notificaciones_enviadas (usuario_id, recordatorio_id, tipo, estado, motivo, enviada_en, detalle) " +
                            "VALUES (?, ?, 'RECORDATORIO', 'ENVIADA', NULL, ?, 'detalle')",
                    usuarioId, recordatorioId, ahora);
        }

        PuedeEnviarService.EnvioDecision decision = puedeEnviarService.puedeEnviar(usuarioId, habitoId, recordatorioId);

        assertThat(decision.permitido()).isFalse();
        assertThat(decision.motivo()).isEqualTo(MotivoNotificacion.LIMITE);
    }

    @Test
    void puedeEnviarPermiteCuandoEnviadasSonMenoresAlLimite() {
        jdbcTemplate.update(
                "INSERT INTO preferencias_notificacion (usuario_id, notificaciones_activas, limite_diario, updated_at) " +
                        "VALUES (?, TRUE, 5, NOW())", usuarioId);

        LocalDateTime ahora = LocalDateTime.now();
        jdbcTemplate.update(
                "INSERT INTO notificaciones_enviadas (usuario_id, recordatorio_id, tipo, estado, motivo, enviada_en, detalle) " +
                        "VALUES (?, ?, 'RECORDATORIO', 'ENVIADA', NULL, ?, 'detalle')",
                usuarioId, recordatorioId, ahora);

        PuedeEnviarService.EnvioDecision decision = puedeEnviarService.puedeEnviar(usuarioId, habitoId, recordatorioId);

        assertThat(decision.permitido()).isTrue();
        assertThat(decision.motivo()).isNull();
    }

    @Test
    void omitidasNoConsumenElLimite() {
        jdbcTemplate.update(
                "INSERT INTO preferencias_notificacion (usuario_id, notificaciones_activas, limite_diario, updated_at) " +
                        "VALUES (?, TRUE, 1, NOW())", usuarioId);

        LocalDateTime ahora = LocalDateTime.now();
        jdbcTemplate.update(
                "INSERT INTO notificaciones_enviadas (usuario_id, recordatorio_id, tipo, estado, motivo, enviada_en, detalle) " +
                        "VALUES (?, ?, 'RECORDATORIO', 'OMITIDA', 'LIMITE', ?, 'detalle')",
                usuarioId, recordatorioId, ahora);

        PuedeEnviarService.EnvioDecision decision = puedeEnviarService.puedeEnviar(usuarioId, habitoId, recordatorioId);

        assertThat(decision.permitido()).isTrue();
        assertThat(decision.motivo()).isNull();
    }
}
