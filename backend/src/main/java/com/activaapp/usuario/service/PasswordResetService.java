package com.activaapp.usuario.service;

import com.activaapp.common.api.BadRequestException;
import com.activaapp.common.api.ErrorResponse;
import com.activaapp.common.api.NotFoundException;
import com.activaapp.common.api.TooManyRequestsException;
import com.activaapp.common.util.EmailNormalizer;
import com.activaapp.usuario.entity.PasswordResetToken;
import com.activaapp.usuario.entity.Usuario;
import com.activaapp.usuario.repository.PasswordResetTokenRepository;
import com.activaapp.usuario.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.Base64;
import java.util.Deque;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PasswordResetService {

    private static final Logger log = LoggerFactory.getLogger(PasswordResetService.class);
    private static final int MAX_SOLICITUDES_POR_IP = 5;
    private static final int MAX_SOLICITUDES_POR_CORREO = 3;
    private static final Duration VENTANA = Duration.ofHours(1);

    private final PasswordResetTokenRepository tokenRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final Optional<JavaMailSender> mailSender;
    private final Clock clock;
    private final long ttlMin;
    private final String urlBase;
    private final String remitente;
    private final boolean exposeToken;
    private final SecureRandom random = new SecureRandom();
    private final ConcurrentHashMap<String, Deque<Instant>> solicitudesPorIp = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Deque<Instant>> solicitudesPorCorreo = new ConcurrentHashMap<>();

    public PasswordResetService(PasswordResetTokenRepository tokenRepository,
                                UsuarioRepository usuarioRepository,
                                PasswordEncoder passwordEncoder,
                                Optional<JavaMailSender> mailSender,
                                Clock clock,
                                @Value("${app.reset.ttl-min:30}") long ttlMin,
                                @Value("${app.reset.url:http://localhost:5173/restablecer?token=}") String urlBase,
                                @Value("${app.reset.from:no-reply@activaapp.local}") String remitente,
                                @Value("${app.reset.expose-token:true}") boolean exposeToken) {
        this.tokenRepository = tokenRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
        this.clock = clock;
        this.ttlMin = ttlMin;
        this.urlBase = urlBase;
        this.remitente = remitente;
        this.exposeToken = exposeToken;
    }

    @Transactional
    public String solicitarRecuperacion(String email, String ip) {
        String correo = EmailNormalizer.normalize(email);
        String correoHash = hash(correo);
        String ipHash = hash(ip);
        Instant ahora = Instant.now(clock);

        verificarLimite(ipHash, correoHash, ahora);

        Usuario usuario = usuarioRepository.findByEmail(correo)
                .orElseThrow(() -> {
                    log.info("Recuperacion solicitada para correo no registrado correo_hash={}", correoHash);
                    return new NotFoundException("No encontramos una cuenta con ese correo");
                });

        List<PasswordResetToken> anteriores = tokenRepository.findAllByUsuarioIdAndUsadoFalse(usuario.getId());
        anteriores.forEach(token -> token.setUsado(true));
        tokenRepository.saveAll(anteriores);

        String token = generarToken();
        String tokenHash = hash(token);
        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setUsuario(usuario);
        resetToken.setTokenHash(tokenHash);
        resetToken.setExpiraEn(LocalDateTime.now(clock).plusMinutes(ttlMin));
        resetToken.setUsado(false);
        tokenRepository.save(resetToken);

        enviarCorreo(usuario.getEmail(), urlBase + token, correoHash, tokenHash);
        return "Te enviamos un enlace a tu correo para restablecer tu contraseña.";
    }

    @Transactional
    public String restablecerPassword(String token, String password) {
        String tokenHash = hash(token);
        PasswordResetToken resetToken = tokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(this::tokenExpirado);
        LocalDateTime ahora = LocalDateTime.now(clock);
        if (resetToken.isUsado() || !resetToken.getExpiraEn().isAfter(ahora)) {
            throw tokenExpirado();
        }

        Usuario usuario = resetToken.getUsuario();
        usuario.setPasswordHash(passwordEncoder.encode(password));
        usuarioRepository.save(usuario);
        resetToken.setUsado(true);
        tokenRepository.save(resetToken);
        log.info("Contrasena actualizada usuario_id={} token_hash={}", usuario.getId(), tokenHash);
        return "Contraseña actualizada correctamente.";
    }

    private void verificarLimite(String ipHash, String correoHash, Instant ahora) {
        Deque<Instant> porIp = solicitudesPorIp.computeIfAbsent(ipHash, clave -> new ArrayDeque<>());
        Deque<Instant> porCorreo = solicitudesPorCorreo.computeIfAbsent(correoHash, clave -> new ArrayDeque<>());
        podar(porIp, ahora);
        podar(porCorreo, ahora);

        if (porIp.size() < MAX_SOLICITUDES_POR_IP && porCorreo.size() < MAX_SOLICITUDES_POR_CORREO) {
            porIp.add(ahora);
            porCorreo.add(ahora);
            return;
        }

        long retryAfter = calcularRetryAfter(porIp, porCorreo, ahora);
        log.warn("Limite de recuperacion excedido ip_hash={} correo_hash={} retry_after={}",
                ipHash, correoHash, retryAfter);
        throw new TooManyRequestsException("RATE_LIMIT_EXCEDIDO",
                "Demasiadas solicitudes. Intenta nuevamente más tarde.",
                List.of(new ErrorResponse.ErrorDetail("retry_after", String.valueOf(retryAfter))),
                retryAfter);
    }

    private void podar(Deque<Instant> historial, Instant ahora) {
        Instant corte = ahora.minus(VENTANA);
        while (!historial.isEmpty() && historial.peek().isBefore(corte)) {
            historial.poll();
        }
    }

    private long calcularRetryAfter(Deque<Instant> porIp, Deque<Instant> porCorreo, Instant ahora) {
        long porIpSeconds = porIp.size() >= MAX_SOLICITUDES_POR_IP
                ? segundosHastaLibre(porIp.peek(), ahora)
                : Long.MAX_VALUE;
        long porCorreoSeconds = porCorreo.size() >= MAX_SOLICITUDES_POR_CORREO
                ? segundosHastaLibre(porCorreo.peek(), ahora)
                : Long.MAX_VALUE;
        return Math.max(1, Math.min(porIpSeconds, porCorreoSeconds));
    }

    private long segundosHastaLibre(Instant masAntiguo, Instant ahora) {
        long transcurridos = Duration.between(masAntiguo, ahora).getSeconds();
        return Math.max(1, VENTANA.getSeconds() - transcurridos);
    }

    private void enviarCorreo(String destino, String enlace, String correoHash, String tokenHash) {
        String modo = exposeToken ? "desarrollo" : "produccion";
        if (mailSender.isEmpty()) {
            log.info("SMTP no configurado modo={} correo_hash={} token_hash={}", modo, correoHash, tokenHash);
            return;
        }
        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setFrom(remitente);
        mensaje.setTo(destino);
        mensaje.setSubject("Restablece tu contraseña");
        mensaje.setText("Usa este enlace para restablecer tu contraseña: " + enlace
                + "\nEl enlace vence en " + ttlMin + " minutos.");
        mailSender.get().send(mensaje);
        log.info("Correo de recuperacion enviado modo={} correo_hash={} token_hash={}", modo, correoHash, tokenHash);
    }

    private BadRequestException tokenExpirado() {
        return new BadRequestException("TOKEN_EXPIRADO", "Este enlace ha expirado. Solicita uno nuevo.");
    }

    private String generarToken() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hash(String valor) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest((valor == null ? "" : valor).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 no disponible", ex);
        }
    }
}
