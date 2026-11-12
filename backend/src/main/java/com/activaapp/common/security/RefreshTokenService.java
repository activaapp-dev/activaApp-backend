package com.activaapp.common.security;

import com.activaapp.common.api.UnauthorizedException;
import com.activaapp.common.config.AppProperties;
import com.activaapp.usuario.entity.RefreshToken;
import com.activaapp.usuario.entity.Usuario;
import com.activaapp.usuario.repository.RefreshTokenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final AppProperties properties;
    private final Clock clock;
    private final SecureRandom secureRandom = new SecureRandom();

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository,
                               AppProperties properties, Clock clock) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.properties = properties;
        this.clock = clock;
    }

    @Transactional
    public String create(Usuario usuario) {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        RefreshToken token = new RefreshToken();
        token.setUsuario(usuario);
        token.setTokenHash(hash(rawToken));
        token.setExpiraEn(LocalDateTime.now(clock).plusDays(properties.getJwt().getRefreshDays()));
        token.setRevocado(false);
        refreshTokenRepository.save(token);
        return rawToken;
    }

    @Transactional(readOnly = true)
    public RefreshToken validate(String rawToken) {
        RefreshToken token = refreshTokenRepository.findByTokenHash(hash(rawToken))
                .orElseThrow(() -> invalidToken());
        if (token.isRevocado() || !token.getExpiraEn().isAfter(LocalDateTime.now(clock))) {
            throw invalidToken();
        }
        return token;
    }

    @Transactional
    public String rotate(String rawToken) {
        RefreshToken current = validate(rawToken);
        current.setRevocado(true);
        refreshTokenRepository.save(current);
        return create(current.getUsuario());
    }

    @Transactional
    public void revoke(String rawToken) {
        refreshTokenRepository.findByTokenHash(hash(rawToken)).ifPresent(token -> {
            token.setRevocado(true);
            refreshTokenRepository.save(token);
        });
    }

    private UnauthorizedException invalidToken() {
        return new UnauthorizedException("TOKEN_INVALIDO", "Sesión inválida. Inicia sesión nuevamente.");
    }

    private String hash(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(rawToken.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 no disponible", ex);
        }
    }
}
