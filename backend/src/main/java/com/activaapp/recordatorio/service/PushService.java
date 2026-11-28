package com.activaapp.recordatorio.service;

import com.activaapp.recordatorio.entity.PushSubscription;
import com.activaapp.recordatorio.push.VapidKeys;
import com.activaapp.recordatorio.push.WebPushCipher;
import com.activaapp.recordatorio.repository.PushSubscriptionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.time.Clock;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Service
public class PushService {

    private static final Logger log = LoggerFactory.getLogger(PushService.class);

    private final VapidKeys vapidKeys;
    private final WebPushCipher cifrador;
    private final ObjectMapper objectMapper;
    private final PushSubscriptionRepository suscripcionRepository;
    private final Clock clock;
    private final HttpClient cliente;

    public PushService(VapidKeys vapidKeys, WebPushCipher cifrador, ObjectMapper objectMapper,
                       PushSubscriptionRepository suscripcionRepository, Clock clock) {
        this.vapidKeys = vapidKeys;
        this.cifrador = cifrador;
        this.objectMapper = objectMapper;
        this.suscripcionRepository = suscripcionRepository;
        this.clock = clock;
        this.cliente = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    }

    @Transactional
    public Resultado enviar(PushSubscription suscripcion, String titulo, String mensaje) {
        return enviar(suscripcion, titulo, mensaje, null);
    }

    @Transactional
    public Resultado enviar(PushSubscription suscripcion, String titulo, String mensaje, Long habitoId) {
        try {
            Map<String, Object> contenido = new HashMap<>();
            contenido.put("title", titulo);
            contenido.put("body", mensaje);
            if (habitoId != null) {
                contenido.put("habito_id", habitoId);
            }
            String payload = objectMapper.writeValueAsString(contenido);
            byte[] cuerpo = cifrador.cifrar(payload.getBytes(StandardCharsets.UTF_8),
                    suscripcion.getP256dh(), suscripcion.getAuth());

            HttpRequest solicitud = HttpRequest.newBuilder(URI.create(suscripcion.getEndpoint()))
                    .timeout(Duration.ofSeconds(10))
                    .header("Authorization", vapidKeys.authorization(suscripcion.getEndpoint(), clock))
                    .header("TTL", String.valueOf(vapidKeys.getTtlSeconds()))
                    .header("Urgency", "normal")
                    .header("Content-Encoding", "aes128gcm")
                    .header("Content-Type", "application/octet-stream")
                    .POST(HttpRequest.BodyPublishers.ofByteArray(cuerpo))
                    .build();

            HttpResponse<Void> respuesta = cliente.send(solicitud, HttpResponse.BodyHandlers.discarding());
            int estado = respuesta.statusCode();

            if (estado == 404 || estado == 410) {
                suscripcion.setActiva(false);
                suscripcionRepository.saveAndFlush(suscripcion);
                log.info("Suscripción push desactivada por estado {}", estado);
                return new Resultado(false, estado, true);
            }
            if (estado >= 200 && estado < 300) {
                log.info("Push enviada con estado {}", estado);
                return new Resultado(true, estado, false);
            }
            log.warn("Push no enviada; estado {}", estado);
            return new Resultado(false, estado, false);
        } catch (IOException ex) {
            log.warn("Push no enviada por error de E/S");
            return new Resultado(false, 0, false);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            log.warn("Push interrumpida");
            return new Resultado(false, 0, false);
        } catch (GeneralSecurityException ex) {
            log.warn("Push no enviada por error de cifrado");
            return new Resultado(false, 0, false);
        } catch (IllegalArgumentException ex) {
            log.warn("Push no enviada por suscripción inválida");
            return new Resultado(false, 0, false);
        }
    }

    public record Resultado(boolean enviado, int status, boolean suscripcionDesactivada) {
    }
}
