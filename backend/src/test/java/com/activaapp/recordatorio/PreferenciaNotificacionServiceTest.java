package com.activaapp.recordatorio;

import com.activaapp.common.api.BadRequestException;
import com.activaapp.recordatorio.dto.ActualizarEstadoHabitoRequest;
import com.activaapp.recordatorio.dto.ActualizarEstadoRecordatorioRequest;
import com.activaapp.recordatorio.dto.ActualizarPreferenciaNotificacionRequest;
import com.activaapp.recordatorio.dto.PreferenciaHabitoResponse;
import com.activaapp.recordatorio.dto.PreferenciaNotificacionResponse;
import com.activaapp.recordatorio.service.PreferenciaNotificacionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
class PreferenciaNotificacionServiceTest {

    @Autowired
    private PreferenciaNotificacionService preferenciaService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Long usuarioId;
    private Long habitoId;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DELETE FROM recordatorios");
        jdbcTemplate.update("DELETE FROM preferencias_habito_notificacion");
        jdbcTemplate.update("DELETE FROM preferencias_notificacion");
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
    }

    @Test
    void obtenerPreferenciasDevuelveValoresPorDefecto() {
        PreferenciaNotificacionResponse prefs = preferenciaService.obtenerPreferencias(usuarioId);

        assertThat(prefs.notificacionesActivas()).isTrue();
        assertThat(prefs.limiteDiario()).isEqualTo(5);
    }

    @Test
    void actualizarPreferenciasCambiaActivasYLimite() {
        ActualizarPreferenciaNotificacionRequest request =
                new ActualizarPreferenciaNotificacionRequest(false, 3);

        PreferenciaNotificacionResponse prefs = preferenciaService.actualizarPreferencias(usuarioId, request);

        assertThat(prefs.notificacionesActivas()).isFalse();
        assertThat(prefs.limiteDiario()).isEqualTo(3);
    }

    @Test
    void actualizarPreferenciasSoloActivas() {
        ActualizarPreferenciaNotificacionRequest request =
                new ActualizarPreferenciaNotificacionRequest(false, null);

        PreferenciaNotificacionResponse prefs = preferenciaService.actualizarPreferencias(usuarioId, request);

        assertThat(prefs.notificacionesActivas()).isFalse();
        assertThat(prefs.limiteDiario()).isEqualTo(5);
    }

    @Test
    void limiteFueraDeRangoSeRechaza() {
        assertThatThrownBy(() -> preferenciaService.actualizarPreferencias(usuarioId,
                new ActualizarPreferenciaNotificacionRequest(true, 0)))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("El límite debe estar entre 1 y 10.");

        assertThatThrownBy(() -> preferenciaService.actualizarPreferencias(usuarioId,
                new ActualizarPreferenciaNotificacionRequest(true, 11)))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("El límite debe estar entre 1 y 10.");
    }

    @Test
    void limiteDentroDeRangoSeAcepta() {
        PreferenciaNotificacionResponse prefs = preferenciaService.actualizarPreferencias(usuarioId,
                new ActualizarPreferenciaNotificacionRequest(true, 1));

        assertThat(prefs.limiteDiario()).isEqualTo(1);

        prefs = preferenciaService.actualizarPreferencias(usuarioId,
                new ActualizarPreferenciaNotificacionRequest(true, 10));
        assertThat(prefs.limiteDiario()).isEqualTo(10);
    }

    @Test
    void obtenerPreferenciaHabitoDevuelveActivaPorDefecto() {
        PreferenciaHabitoResponse resp = preferenciaService.obtenerPreferenciaHabito(usuarioId, habitoId);

        assertThat(resp.habitoId()).isEqualTo(habitoId);
        assertThat(resp.activa()).isTrue();
    }

    @Test
    void actualizarPreferenciaHabitoDesactivaYReactiva() {
        PreferenciaHabitoResponse desactivada = preferenciaService.actualizarPreferenciaHabito(
                usuarioId, habitoId, new ActualizarEstadoHabitoRequest(false));

        assertThat(desactivada.activa()).isFalse();

        PreferenciaHabitoResponse reactivada = preferenciaService.actualizarPreferenciaHabito(
                usuarioId, habitoId, new ActualizarEstadoHabitoRequest(true));

        assertThat(reactivada.activa()).isTrue();
    }

    @Test
    void actualizarEstadoRecordatorioCambiaActivo() {
        jdbcTemplate.update(
                "INSERT INTO recordatorios (habito_id, usuario_id, mensaje, hora, dias_semana, activo, created_at, updated_at) " +
                        "VALUES (?, ?, 'Hora de caminar', '20:30:00', '1,2,3,4,5', TRUE, NOW(), NOW())",
                habitoId, usuarioId);
        Long recordatorioId = jdbcTemplate.queryForObject(
                "SELECT MAX(id) FROM recordatorios WHERE usuario_id = ?", Long.class, usuarioId);

        preferenciaService.actualizarEstadoRecordatorio(usuarioId, recordatorioId,
                new ActualizarEstadoRecordatorioRequest(false));

        assertThat(jdbcTemplate.queryForObject(
                "SELECT activo FROM recordatorios WHERE id = ?", Boolean.class, recordatorioId)).isFalse();
    }
}
