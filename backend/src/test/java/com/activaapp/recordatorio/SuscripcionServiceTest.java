package com.activaapp.recordatorio;

import com.activaapp.common.api.BadRequestException;
import com.activaapp.recordatorio.dto.PushSubscriptionRequest;
import com.activaapp.recordatorio.dto.PushSubscriptionResponse;
import com.activaapp.recordatorio.repository.PushSubscriptionRepository;
import com.activaapp.recordatorio.service.SuscripcionService;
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
class SuscripcionServiceTest {

    @Autowired
    private SuscripcionService suscripcionService;

    @Autowired
    private PushSubscriptionRepository suscripcionRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Long usuarioUno;
    private Long usuarioDos;

    @BeforeEach
    void setUp() {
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
        jdbcTemplate.update(
                "INSERT INTO usuarios (nombre_completo, email, password_hash, rol, estado, intentos_fallidos, created_at, updated_at) " +
                        "VALUES ('Luis Gómez', 'luis@correo.com', 'hash', 'ESTUDIANTE', 'ACTIVO', 0, NOW(), NOW())");
        usuarioUno = jdbcTemplate.queryForObject(
                "SELECT MAX(id) FROM usuarios WHERE email = 'ana@correo.com'", Long.class);
        usuarioDos = jdbcTemplate.queryForObject(
                "SELECT MAX(id) FROM usuarios WHERE email = 'luis@correo.com'", Long.class);
    }

    @Test
    void crearGuardaSuscripcionActiva() {
        PushSubscriptionResponse respuesta = suscripcionService.crear(usuarioUno,
                new PushSubscriptionRequest("https://push.example/1", "p256dh", "auth"));

        assertThat(respuesta.id()).isNotNull();
        assertThat(suscripcionRepository.findById(respuesta.id()).orElseThrow().isActiva()).isTrue();
    }

    @Test
    void crearEsIdempotentePorEndpointDelMismoUsuario() {
        PushSubscriptionRequest request = new PushSubscriptionRequest("https://push.example/1", "p256dh", "auth");

        PushSubscriptionResponse primera = suscripcionService.crear(usuarioUno, request);
        PushSubscriptionResponse segunda = suscripcionService.crear(usuarioUno, request);

        assertThat(segunda.id()).isEqualTo(primera.id());
        assertThat(suscripcionRepository.countByUsuarioId(usuarioUno)).isEqualTo(1);
    }

    @Test
    void endpointDeOtroUsuarioSeRechaza() {
        suscripcionService.crear(usuarioUno, new PushSubscriptionRequest("https://push.example/1", "p256dh", "auth"));

        assertThatThrownBy(() -> suscripcionService.crear(usuarioDos,
                new PushSubscriptionRequest("https://push.example/1", "p256dh", "auth")))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("La solicitud no es válida.");
    }
}
