package com.activaapp.recordatorio;

import com.activaapp.recordatorio.entity.EstadoNotificacion;
import com.activaapp.recordatorio.entity.MotivoNotificacion;
import com.activaapp.recordatorio.entity.NotificacionEnviada;
import com.activaapp.recordatorio.repository.NotificacionEnviadaRepository;
import com.activaapp.recordatorio.service.NotificacionScheduler;
import com.activaapp.recordatorio.service.PushService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles("test")
class NotificacionSchedulerTest {

    @MockBean
    private PushService pushService;

    @Autowired
    private NotificacionScheduler scheduler;

    @Autowired
    private NotificacionEnviadaRepository notificacionRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Long usuarioId;
    private Long habitoId;
    private LocalDate hoy;
    private LocalDateTime ahora;
    private String dias;

    @BeforeEach
    void setUp() {
        Mockito.reset(pushService);

        jdbcTemplate.update("DELETE FROM notificaciones_enviadas");
        jdbcTemplate.update("DELETE FROM push_subscriptions");
        jdbcTemplate.update("DELETE FROM preferencias_habito_notificacion");
        jdbcTemplate.update("DELETE FROM preferencias_notificacion");
        jdbcTemplate.update("DELETE FROM recordatorios");
        jdbcTemplate.update("DELETE FROM habitos");
        jdbcTemplate.update("DELETE FROM usuarios");

        jdbcTemplate.update(
                "INSERT INTO usuarios (nombre_completo, email, password_hash, rol, estado, intentos_fallidos, created_at, updated_at) " +
                        "VALUES ('Ana Pérez', 'ana@correo.com', 'hash', 'ESTUDIANTE', 'ACTIVO', 0, NOW(), NOW())");
        usuarioId = jdbcTemplate.queryForObject(
                "SELECT MAX(id) FROM usuarios WHERE email = 'ana@correo.com'", Long.class);

        hoy = LocalDate.now(ZoneId.of("America/Bogota"));
        ahora = hoy.atTime(20, 30);
        dias = String.valueOf(ahora.getDayOfWeek().getValue());
        habitoId = insertarHabito(true);
    }

    @Test
    void enviaRecordatorioYRegistraEnvio() {
        Long recordatorioId = insertarRecordatorio(LocalTime.of(20, 30));
        insertarSuscripcion("https://push.example/1");
        when(pushService.enviar(any(), eq("Caminar 20 min"), eq("Hora de caminar"), anyLong()))
                .thenReturn(new PushService.Resultado(true, 201, false));

        scheduler.procesar(ahora);

        verify(pushService).enviar(any(), eq("Caminar 20 min"), eq("Hora de caminar"), anyLong());
        List<NotificacionEnviada> registros = registros();
        assertThat(registros).hasSize(1);
        assertThat(registros.get(0).getEstado()).isEqualTo(EstadoNotificacion.ENVIADA);
        assertThat(registros.get(0).getMotivo()).isNull();
        assertThat(registros.get(0).getRecordatorioId()).isEqualTo(recordatorioId);
    }

    @Test
    void aplicaLimiteDiarioYOrdenaPorHoraEId() {
        insertarPreferencia(1, true);
        Long primero = insertarRecordatorio(LocalTime.of(20, 30));
        insertarRecordatorio(LocalTime.of(20, 30));
        insertarSuscripcion("https://push.example/1");
        when(pushService.enviar(any(), anyString(), anyString(), anyLong()))
                .thenReturn(new PushService.Resultado(true, 201, false));

        scheduler.procesar(ahora);

        verify(pushService).enviar(any(), anyString(), anyString(), anyLong());
        List<NotificacionEnviada> registros = registros();
        assertThat(registros).hasSize(2);
        NotificacionEnviada enviada = registros.stream()
                .filter(r -> r.getEstado() == EstadoNotificacion.ENVIADA)
                .findFirst().orElseThrow();
        NotificacionEnviada omitida = registros.stream()
                .filter(r -> r.getEstado() == EstadoNotificacion.OMITIDA)
                .findFirst().orElseThrow();
        assertThat(enviada.getRecordatorioId()).isEqualTo(primero);
        assertThat(omitida.getMotivo()).isEqualTo(MotivoNotificacion.LIMITE);
    }

    @Test
    void registraSinPermisoCuandoNoHaySuscripciones() {
        insertarRecordatorio(LocalTime.of(20, 30));

        scheduler.procesar(ahora);

        verify(pushService, never()).enviar(any(), anyString(), anyString(), anyLong());
        assertThat(registros()).hasSize(1);
        assertThat(registros().get(0).getMotivo()).isEqualTo(MotivoNotificacion.SIN_PERMISO);
    }

    @Test
    void omisionNoSeReprogramaElMismoDia() {
        insertarRecordatorio(LocalTime.of(20, 30));

        scheduler.procesar(ahora);
        scheduler.procesar(ahora.plusMinutes(1));

        verify(pushService, never()).enviar(any(), anyString(), anyString(), anyLong());
        assertThat(registros()).hasSize(1);
        assertThat(registros().get(0).getMotivo()).isEqualTo(MotivoNotificacion.SIN_PERMISO);
    }

    @Test
    void registraSinSuscripcionCuandoTodasEstanInactivas() {
        insertarRecordatorio(LocalTime.of(20, 30));
        jdbcTemplate.update(
                "INSERT INTO push_subscriptions (usuario_id, endpoint, p256dh, auth, activa, created_at, updated_at) " +
                        "VALUES (?, 'https://push.example/1', 'clave', 'secreto', FALSE, NOW(), NOW())",
                usuarioId);

        scheduler.procesar(ahora);

        verify(pushService, never()).enviar(any(), anyString(), anyString(), anyLong());
        assertThat(registros().get(0).getMotivo()).isEqualTo(MotivoNotificacion.SIN_SUSCRIPCION);
    }

    @Test
    void registraHabitoOffCuandoHabitoEstaInactivo() {
        jdbcTemplate.update("UPDATE habitos SET activo = FALSE WHERE id = ?", habitoId);
        insertarRecordatorio(LocalTime.of(20, 30));
        insertarSuscripcion("https://push.example/1");

        scheduler.procesar(ahora);

        verify(pushService, never()).enviar(any(), anyString(), anyString(), anyLong());
        assertThat(registros().get(0).getMotivo()).isEqualTo(MotivoNotificacion.HABITO_OFF);
    }

    @Test
    void rotaSuscripcionDesactivadaAnte404() {
        insertarRecordatorio(LocalTime.of(20, 30));
        String primero = "https://push.example/1";
        String segundo = "https://push.example/2";
        insertarSuscripcion(primero);
        insertarSuscripcion(segundo);

        when(pushService.enviar(argThat(s -> s != null && primero.equals(s.getEndpoint())), anyString(), anyString(), anyLong()))
                .thenReturn(new PushService.Resultado(false, 404, true));
        when(pushService.enviar(argThat(s -> s != null && segundo.equals(s.getEndpoint())), anyString(), anyString(), anyLong()))
                .thenReturn(new PushService.Resultado(true, 201, false));

        scheduler.procesar(ahora);

        verify(pushService).enviar(argThat(s -> s != null && primero.equals(s.getEndpoint())), anyString(), anyString(), anyLong());
        verify(pushService).enviar(argThat(s -> s != null && segundo.equals(s.getEndpoint())), anyString(), anyString(), anyLong());
        assertThat(registros()).hasSize(1);
        assertThat(registros().get(0).getEstado()).isEqualTo(EstadoNotificacion.ENVIADA);
    }

    private Long insertarHabito(boolean activo) {
        jdbcTemplate.update(
                "INSERT INTO habitos (usuario_id, nombre, nombre_normalizado, categoria, frecuencia, dias_semana, duracion_dias, activo, created_at, updated_at) " +
                        "VALUES (?, 'Caminar 20 min', 'caminar 20 min', 'ACTIVIDAD_FISICA', 'SEMANAL', ?, 30, ?, NOW(), NOW())",
                usuarioId, dias, activo);
        return jdbcTemplate.queryForObject("SELECT MAX(id) FROM habitos WHERE usuario_id = ?", Long.class, usuarioId);
    }

    private Long insertarRecordatorio(LocalTime hora) {
        jdbcTemplate.update(
                "INSERT INTO recordatorios (habito_id, usuario_id, mensaje, hora, dias_semana, activo, created_at, updated_at) " +
                        "VALUES (?, ?, 'Hora de caminar', ?, ?, TRUE, NOW(), NOW())",
                habitoId, usuarioId, hora, dias);
        return jdbcTemplate.queryForObject(
                "SELECT MAX(id) FROM recordatorios WHERE usuario_id = ?", Long.class, usuarioId);
    }

    private void insertarSuscripcion(String endpoint) {
        jdbcTemplate.update(
                "INSERT INTO push_subscriptions (usuario_id, endpoint, p256dh, auth, activa, created_at, updated_at) " +
                        "VALUES (?, ?, 'clave', 'secreto', TRUE, NOW(), NOW())",
                usuarioId, endpoint);
    }

    private void insertarPreferencia(int limite, boolean activas) {
        jdbcTemplate.update(
                "INSERT INTO preferencias_notificacion (usuario_id, notificaciones_activas, limite_diario, updated_at) " +
                        "VALUES (?, ?, ?, NOW())",
                usuarioId, activas, limite);
    }

    private List<NotificacionEnviada> registros() {
        return notificacionRepository.findByUsuarioIdAndEnviadaEnBetweenOrderByEnviadaEnDesc(
                usuarioId, hoy.atStartOfDay(), hoy.plusDays(1).atStartOfDay());
    }
}
