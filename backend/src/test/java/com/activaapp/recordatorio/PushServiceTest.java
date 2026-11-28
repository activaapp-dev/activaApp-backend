package com.activaapp.recordatorio;

import com.activaapp.recordatorio.entity.PushSubscription;
import com.activaapp.recordatorio.repository.PushSubscriptionRepository;
import com.activaapp.recordatorio.service.PushService;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.net.InetSocketAddress;
import java.security.KeyPair;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class PushServiceTest {

    @Autowired
    private PushService pushService;

    @Autowired
    private PushSubscriptionRepository suscripcionRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private HttpServer servidor;
    private String endpoint;
    private PushSubscription suscripcion;
    private final AtomicInteger estado = new AtomicInteger(201);
    private final AtomicReference<String> autorizacion = new AtomicReference<>();
    private final AtomicReference<String> codificacion = new AtomicReference<>();
    private final AtomicInteger longitudCuerpo = new AtomicInteger();

    @BeforeEach
    void setUp() throws Exception {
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
        Long usuarioId = jdbcTemplate.queryForObject(
                "SELECT MAX(id) FROM usuarios WHERE email = 'ana@correo.com'", Long.class);

        estado.set(201);
        autorizacion.set(null);
        codificacion.set(null);
        longitudCuerpo.set(0);

        servidor = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        servidor.createContext("/push", exchange -> {
            autorizacion.set(exchange.getRequestHeaders().getFirst("Authorization"));
            codificacion.set(exchange.getRequestHeaders().getFirst("Content-Encoding"));
            longitudCuerpo.set(exchange.getRequestBody().readAllBytes().length);
            exchange.sendResponseHeaders(estado.get(), -1);
            exchange.close();
        });
        servidor.start();
        endpoint = "http://127.0.0.1:" + servidor.getAddress().getPort() + "/push";

        KeyPair par = PushTestKeys.generarPar();
        PushSubscription nueva = new PushSubscription();
        nueva.setUsuarioId(usuarioId);
        nueva.setEndpoint(endpoint);
        nueva.setP256dh(PushTestKeys.clavePublica(par));
        nueva.setAuth(PushTestKeys.auth());
        nueva.setActiva(true);
        suscripcion = suscripcionRepository.saveAndFlush(nueva);
    }

    @AfterEach
    void tearDown() {
        if (servidor != null) {
            servidor.stop(0);
        }
    }

    @Test
    void enviaConVapidYCuerpoCifrado() {
        PushService.Resultado resultado = pushService.enviar(suscripcion, "Caminar 20 min", "Hora de caminar");

        assertThat(resultado.enviado()).isTrue();
        assertThat(resultado.status()).isEqualTo(201);
        assertThat(autorizacion.get()).startsWith("vapid t=");
        assertThat(autorizacion.get()).contains(", k=");
        assertThat(codificacion.get()).isEqualTo("aes128gcm");
        assertThat(longitudCuerpo.get()).isGreaterThan(0);
    }

    @Test
    void desactivaSuscripcionAnte404() {
        estado.set(404);

        PushService.Resultado resultado = pushService.enviar(suscripcion, "Caminar 20 min", "Hora de caminar");

        assertThat(resultado.enviado()).isFalse();
        assertThat(resultado.status()).isEqualTo(404);
        assertThat(resultado.suscripcionDesactivada()).isTrue();
        assertThat(suscripcionRepository.findById(suscripcion.getId()).orElseThrow().isActiva()).isFalse();
    }

    @Test
    void desactivaSuscripcionAnte410() {
        estado.set(410);

        PushService.Resultado resultado = pushService.enviar(suscripcion, "Caminar 20 min", "Hora de caminar");

        assertThat(resultado.enviado()).isFalse();
        assertThat(resultado.status()).isEqualTo(410);
        assertThat(suscripcionRepository.findById(suscripcion.getId()).orElseThrow().isActiva()).isFalse();
    }

    @Test
    void errorDistintoDe404O410NoDesactiva() {
        estado.set(500);

        PushService.Resultado resultado = pushService.enviar(suscripcion, "Caminar 20 min", "Hora de caminar");

        assertThat(resultado.enviado()).isFalse();
        assertThat(resultado.status()).isEqualTo(500);
        assertThat(resultado.suscripcionDesactivada()).isFalse();
        assertThat(suscripcionRepository.findById(suscripcion.getId()).orElseThrow().isActiva()).isTrue();
    }
}
