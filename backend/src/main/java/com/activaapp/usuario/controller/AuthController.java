package com.activaapp.usuario.controller;

import com.activaapp.common.api.ApiException;
import com.activaapp.usuario.dto.ForgotPasswordRequest;
import com.activaapp.usuario.dto.LoginRequest;
import com.activaapp.usuario.dto.LoginResponse;
import com.activaapp.usuario.dto.MensajeResponse;
import com.activaapp.usuario.dto.RefreshRequest;
import com.activaapp.usuario.dto.RegistroRequest;
import com.activaapp.usuario.dto.ResetPasswordRequest;
import com.activaapp.usuario.dto.TokenResponse;
import com.activaapp.usuario.service.AuthService;
import com.activaapp.usuario.service.PasswordResetService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final PasswordResetService passwordResetService;

    public AuthController(AuthService authService, PasswordResetService passwordResetService) {
        this.authService = authService;
        this.passwordResetService = passwordResetService;
    }

    @Operation(summary = "Registrar usuario", security = {})
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public LoginResponse register(@Valid @RequestBody RegistroRequest request) {
        try {
            return authService.registrar(request);
        } catch (ApiException ex) {
            throw ex;
        } catch (RuntimeException ex) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "REGISTRO_FALLIDO",
                    "No pudimos completar el registro. Intenta nuevamente.");
        }
    }

    @Operation(summary = "Iniciar sesión", security = {})
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        try {
            return authService.login(request);
        } catch (ApiException ex) {
            throw ex;
        } catch (DataAccessException ex) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "AUTH_NO_DISPONIBLE",
                    "No se pudo conectar con el servidor. Intente de nuevo más tarde.");
        }
    }

    @Operation(summary = "Renovar tokens", security = {})
    @PostMapping("/refresh")
    public TokenResponse refresh(@Valid @RequestBody RefreshRequest request) {
        return authService.refresh(request.refreshToken());
    }

    @Operation(summary = "Cerrar sesión", security = {})
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody RefreshRequest request) {
        authService.logout(request.refreshToken());
    }

    @Operation(summary = "Solicitar recuperación de contraseña", security = {})
    @PostMapping("/forgot-password")
    public ResponseEntity<MensajeResponse> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request,
                                                           HttpServletRequest httpRequest) {
        String mensaje = passwordResetService.solicitarRecuperacion(request.email(), clientIp(httpRequest));
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(new MensajeResponse(mensaje));
    }

    @Operation(summary = "Restablecer contraseña", security = {})
    @PostMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        passwordResetService.restablecerPassword(request.token(), request.password());
        return ResponseEntity.noContent().build();
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
