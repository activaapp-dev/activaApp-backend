package com.activaapp.usuario.service;

import com.activaapp.common.api.BadRequestException;
import com.activaapp.common.api.NotFoundException;
import com.activaapp.common.api.TooManyRequestsException;
import com.activaapp.usuario.entity.PasswordResetToken;
import com.activaapp.usuario.entity.Usuario;
import com.activaapp.usuario.repository.PasswordResetTokenRepository;
import com.activaapp.usuario.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PasswordResetServiceTest {

    @Mock
    private PasswordResetTokenRepository tokenRepository;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JavaMailSender mailSender;

    private Clock clock;
    private PasswordResetService service;

    @BeforeEach
    void setUp() {
        clock = Clock.fixed(Instant.parse("2026-11-27T12:00:00Z"), ZoneOffset.UTC);
        service = new PasswordResetService(tokenRepository, usuarioRepository, passwordEncoder,
                Optional.of(mailSender), clock, 30L,
                "http://localhost:5173/restablecer?token=", "no-reply@activaapp.local", true);
    }

    @Test
    void solicitarRecuperacionGuardaHashInvalidaAnterioresYEnviaCorreo() {
        Usuario usuario = usuario(1L, "ana@activaapp.com");
        PasswordResetToken anterior = token(usuario, "hash-anterior", LocalDateTime.now(clock).plusMinutes(10), false);
        when(usuarioRepository.findByEmail("ana@activaapp.com")).thenReturn(Optional.of(usuario));
        when(tokenRepository.findAllByUsuarioIdAndUsadoFalse(1L)).thenReturn(List.of(anterior));

        String mensaje = service.solicitarRecuperacion(" Ana@ActivaApp.com ", "200.1.2.3");

        assertThat(mensaje).isEqualTo("Te enviamos un enlace a tu correo para restablecer tu contraseña.");
        assertThat(anterior.isUsado()).isTrue();
        verify(tokenRepository).saveAll(List.of(anterior));

        ArgumentCaptor<PasswordResetToken> captor = ArgumentCaptor.forClass(PasswordResetToken.class);
        verify(tokenRepository).save(captor.capture());
        PasswordResetToken guardado = captor.getValue();
        assertThat(guardado.getTokenHash()).hasSize(64).isNotEqualTo("hash-anterior");
        assertThat(guardado.getExpiraEn()).isEqualTo(LocalDateTime.now(clock).plusMinutes(30));
        assertThat(guardado.isUsado()).isFalse();

        ArgumentCaptor<SimpleMailMessage> correo = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(correo.capture());
        assertThat(correo.getValue().getText()).contains("http://localhost:5173/restablecer?token=");
    }

    @Test
    void restablecerPasswordConTokenVigenteActualizaHashYMarcaUsado() throws Exception {
        String raw = "token-valido";
        Usuario usuario = usuario(1L, "ana@activaapp.com");
        PasswordResetToken resetToken = token(usuario, sha256(raw), LocalDateTime.now(clock).plusMinutes(10), false);
        when(tokenRepository.findByTokenHash(sha256(raw))).thenReturn(Optional.of(resetToken));
        when(passwordEncoder.encode("Nueva123!")).thenReturn("bcrypt-nuevo");

        String mensaje = service.restablecerPassword(raw, "Nueva123!");

        assertThat(mensaje).isEqualTo("Contraseña actualizada correctamente.");
        assertThat(usuario.getPasswordHash()).isEqualTo("bcrypt-nuevo");
        assertThat(resetToken.isUsado()).isTrue();
        verify(usuarioRepository).save(usuario);
        verify(tokenRepository).save(resetToken);
    }

    @Test
    void restablecerPasswordConTokenExpiradoFalla() throws Exception {
        String raw = "token-expirado";
        PasswordResetToken resetToken = token(usuario(1L, "ana@activaapp.com"), sha256(raw),
                LocalDateTime.now(clock).minusMinutes(1), false);
        when(tokenRepository.findByTokenHash(sha256(raw))).thenReturn(Optional.of(resetToken));

        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> service.restablecerPassword(raw, "Nueva123!"));

        assertThat(ex.getCode()).isEqualTo("TOKEN_EXPIRADO");
        assertThat(ex.getMessage()).isEqualTo("Este enlace ha expirado. Solicita uno nuevo.");
        verifyNoInteractions(passwordEncoder, usuarioRepository);
    }

    @Test
    void restablecerPasswordConTokenReutilizadoFalla() throws Exception {
        String raw = "token-usado";
        PasswordResetToken resetToken = token(usuario(1L, "ana@activaapp.com"), sha256(raw),
                LocalDateTime.now(clock).plusMinutes(10), true);
        when(tokenRepository.findByTokenHash(sha256(raw))).thenReturn(Optional.of(resetToken));

        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> service.restablecerPassword(raw, "Nueva123!"));

        assertThat(ex.getCode()).isEqualTo("TOKEN_EXPIRADO");
        assertThat(ex.getMessage()).isEqualTo("Este enlace ha expirado. Solicita uno nuevo.");
        verifyNoInteractions(passwordEncoder, usuarioRepository);
    }

    @Test
    void solicitarRecuperacionConCorreoNoRegistradoFalla() {
        when(usuarioRepository.findByEmail("no@activaapp.com")).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class,
                () -> service.solicitarRecuperacion(" no@activaapp.com ", "200.1.2.3"));

        assertThat(ex.getMessage()).isEqualTo("No encontramos una cuenta con ese correo");
        verifyNoInteractions(tokenRepository, mailSender);
    }

    @Test
    void solicitarRecuperacionExcedeLimitePorIpConRetryAfter() {
        when(usuarioRepository.findByEmail(anyString())).thenReturn(Optional.of(usuario(1L, "ana@activaapp.com")));
        when(tokenRepository.findAllByUsuarioIdAndUsadoFalse(anyLong())).thenReturn(List.of());

        for (int i = 0; i < 5; i++) {
            service.solicitarRecuperacion("user" + i + "@activaapp.com", "200.1.2.3");
        }

        TooManyRequestsException ex = assertThrows(TooManyRequestsException.class,
                () -> service.solicitarRecuperacion("otro@activaapp.com", "200.1.2.3"));

        assertThat(ex.getCode()).isEqualTo("RATE_LIMIT_EXCEDIDO");
        assertThat(ex.getRetryAfterSeconds()).isBetween(1L, 3600L);
        verify(mailSender, times(5)).send(any(SimpleMailMessage.class));
    }

    @Test
    void solicitarRecuperacionExcedeLimitePorCorreoConRetryAfter() {
        when(usuarioRepository.findByEmail("ana@activaapp.com"))
                .thenReturn(Optional.of(usuario(1L, "ana@activaapp.com")));
        when(tokenRepository.findAllByUsuarioIdAndUsadoFalse(anyLong())).thenReturn(List.of());

        for (int i = 0; i < 3; i++) {
            service.solicitarRecuperacion("ana@activaapp.com", "200.1.2." + i);
        }

        TooManyRequestsException ex = assertThrows(TooManyRequestsException.class,
                () -> service.solicitarRecuperacion("ana@activaapp.com", "200.1.2.9"));

        assertThat(ex.getRetryAfterSeconds()).isBetween(1L, 3600L);
        verify(mailSender, times(3)).send(any(SimpleMailMessage.class));
    }

    private Usuario usuario(Long id, String email) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setEmail(email);
        usuario.setPasswordHash("hash-anterior");
        return usuario;
    }

    private PasswordResetToken token(Usuario usuario, String tokenHash, LocalDateTime expiraEn, boolean usado) {
        PasswordResetToken token = new PasswordResetToken();
        token.setUsuario(usuario);
        token.setTokenHash(tokenHash);
        token.setExpiraEn(expiraEn);
        token.setUsado(usado);
        return token;
    }

    private String sha256(String valor) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(valor.getBytes(StandardCharsets.UTF_8));
        return HexFormat.of().formatHex(digest);
    }
}
