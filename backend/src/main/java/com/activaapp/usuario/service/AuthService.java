package com.activaapp.usuario.service;

import com.activaapp.common.api.ConflictException;
import com.activaapp.common.api.ErrorResponse;
import com.activaapp.common.api.TooManyRequestsException;
import com.activaapp.common.api.UnauthorizedException;
import com.activaapp.common.security.JwtService;
import com.activaapp.common.security.RefreshTokenService;
import com.activaapp.common.util.EmailNormalizer;
import com.activaapp.usuario.dto.LoginRequest;
import com.activaapp.usuario.dto.LoginResponse;
import com.activaapp.usuario.dto.RegistroRequest;
import com.activaapp.usuario.dto.TokenResponse;
import com.activaapp.usuario.entity.EstadoUsuario;
import com.activaapp.usuario.entity.RefreshToken;
import com.activaapp.usuario.entity.Usuario;
import com.activaapp.usuario.repository.UsuarioRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuthService {

    private static final int MAX_INTENTOS = 5;
    private static final int MINUTOS_BLOQUEO = 15;

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final Clock clock;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                       JwtService jwtService, RefreshTokenService refreshTokenService, Clock clock) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.clock = clock;
    }

    @Transactional
    public LoginResponse registrar(RegistroRequest request) {
        String email = EmailNormalizer.normalize(request.email());
        if (usuarioRepository.existsByEmail(email)) {
            throw emailYaExiste();
        }

        Usuario usuario = new Usuario();
        usuario.setNombreCompleto(request.nombreCompleto().trim());
        usuario.setEmail(email);
        usuario.setPasswordHash(passwordEncoder.encode(request.password()));

        Usuario guardado;
        try {
            guardado = usuarioRepository.saveAndFlush(usuario);
        } catch (DataIntegrityViolationException ex) {
            throw emailYaExiste();
        }
        return buildLoginResponse(guardado);
    }

    public LoginResponse login(LoginRequest request) {
        String email = EmailNormalizer.normalize(request.email());
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(this::invalidCredentials);
        LocalDateTime now = LocalDateTime.now(clock);

        if (usuario.getEstado() != EstadoUsuario.ACTIVO) {
            throw invalidCredentials();
        }
        if (usuario.getBloqueadoHasta() != null && usuario.getBloqueadoHasta().isAfter(now)) {
            throw new TooManyRequestsException("CUENTA_BLOQUEADA",
                    "Demasiados intentos fallidos. Intente de nuevo en 15 minutos.",
                    List.of(new ErrorResponse.ErrorDetail("bloqueado_hasta",
                            usuario.getBloqueadoHasta().toString())));
        }
        if (!passwordEncoder.matches(request.password(), usuario.getPasswordHash())) {
            if (registrarFallo(usuario, now)) {
                throw blocked(usuario);
            }
            throw invalidCredentials();
        }

        usuario.setIntentosFallidos(0);
        usuario.setBloqueadoHasta(null);
        usuarioRepository.save(usuario);
        return buildLoginResponse(usuario);
    }

    @Transactional
    public TokenResponse refresh(String rawRefreshToken) {
        RefreshToken current = refreshTokenService.validate(rawRefreshToken);
        Usuario usuario = current.getUsuario();
        LocalDateTime now = LocalDateTime.now(clock);
        if (usuario.getEstado() != EstadoUsuario.ACTIVO
                || (usuario.getBloqueadoHasta() != null && usuario.getBloqueadoHasta().isAfter(now))) {
            throw new UnauthorizedException("SESION_INVALIDA", "Sesión inválida. Inicia sesión nuevamente.");
        }
        String newRefreshToken = refreshTokenService.rotate(rawRefreshToken);
        String accessToken = jwtService.generateAccessToken(usuario);
        return new TokenResponse(accessToken, newRefreshToken, jwtService.getExpiresInSeconds());
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        refreshTokenService.revoke(rawRefreshToken);
    }

    private LoginResponse buildLoginResponse(Usuario usuario) {
        String accessToken = jwtService.generateAccessToken(usuario);
        String refreshToken = refreshTokenService.create(usuario);
        return new LoginResponse(usuario.getId(), usuario.getNombreCompleto(), usuario.getEmail(),
                usuario.getRol(), accessToken, refreshToken, jwtService.getExpiresInSeconds());
    }

    private boolean registrarFallo(Usuario usuario, LocalDateTime now) {
        int intentos = usuario.getIntentosFallidos() + 1;
        boolean bloqueado = intentos >= MAX_INTENTOS;
        if (bloqueado) {
            usuario.setIntentosFallidos(0);
            usuario.setBloqueadoHasta(now.plusMinutes(MINUTOS_BLOQUEO));
        } else {
            usuario.setIntentosFallidos(intentos);
        }
        usuarioRepository.save(usuario);
        return bloqueado;
    }

    private TooManyRequestsException blocked(Usuario usuario) {
        return new TooManyRequestsException("CUENTA_BLOQUEADA",
                "Demasiados intentos fallidos. Intente de nuevo en 15 minutos.",
                List.of(new ErrorResponse.ErrorDetail("bloqueado_hasta",
                        usuario.getBloqueadoHasta().toString())));
    }

    private UnauthorizedException invalidCredentials() {
        return new UnauthorizedException("CREDENCIALES_INVALIDAS", "Usuario o contraseña inválidos.");
    }

    private ConflictException emailYaExiste() {
        return new ConflictException("EMAIL_YA_EXISTE", "Este correo ya tiene una cuenta registrada.");
    }
}
