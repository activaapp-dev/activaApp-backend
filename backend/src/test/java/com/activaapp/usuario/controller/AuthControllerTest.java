package com.activaapp.usuario.controller;

import com.activaapp.common.api.BadRequestException;
import com.activaapp.common.api.TooManyRequestsException;
import com.activaapp.common.security.JwtService;
import com.activaapp.common.security.UsuarioDetailsService;
import com.activaapp.common.security.UsuarioPrincipal;
import com.activaapp.usuario.dto.LoginRequest;
import com.activaapp.usuario.dto.LoginResponse;
import com.activaapp.usuario.dto.RegistroRequest;
import com.activaapp.usuario.entity.EstadoUsuario;
import com.activaapp.usuario.entity.Rol;
import com.activaapp.usuario.entity.Usuario;
import com.activaapp.usuario.service.AuthService;
import com.activaapp.usuario.service.PasswordResetService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {AuthController.class, UsuarioController.class})
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    @MockBean
    private PasswordResetService passwordResetService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private UsuarioDetailsService usuarioDetailsService;

    @Test
    void registerDevuelve201ConTokens() throws Exception {
        LoginResponse response = new LoginResponse(1L, "Ana Pérez", "ana@correo.com",
                Rol.ESTUDIANTE, "access", "refresh", 1800L);
        when(authService.registrar(any(RegistroRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre_completo":"Ana Pérez","email":" Ana@Correo.com ","password":"Secreta123","confirmacion":"Secreta123"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre_completo").value("Ana Pérez"))
                .andExpect(jsonPath("$.access_token").value("access"))
                .andExpect(jsonPath("$.refresh_token").value("refresh"))
                .andExpect(jsonPath("$.expires_in").value(1800));
    }

    @Test
    void registerConCampoVacioDevuelve400CampoObligatorio() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre_completo":"","email":"ana@correo.com","password":"Secreta123","confirmacion":"Secreta123"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("CAMPO_OBLIGATORIO"))
                .andExpect(jsonPath("$.message").value("Este campo es obligatorio."));
    }

    @Test
    void registerConPasswordDistintoDevuelve400PasswordNoCoincide() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre_completo":"Ana Pérez","email":"ana@correo.com","password":"Secreta123","confirmacion":"Distinta123"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PASSWORD_NO_COINCIDE"))
                .andExpect(jsonPath("$.message").value("Las contraseñas no coinciden"));
    }

    @Test
    void registerConPasswordDeDosCategoriasDevuelve400PasswordDebil() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre_completo":"Ana Pérez","email":"ana@correo.com","password":"debil1234","confirmacion":"debil1234"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PASSWORD_DEBIL"))
                .andExpect(jsonPath("$.message").value("La contraseña debe tener al menos 8 caracteres e incluir al menos 3 de las 4 categorías: mayúsculas, minúsculas, números y caracteres especiales."));
    }

    @Test
    void registerConPasswordDeTresCategoriasDevuelve201() throws Exception {
        LoginResponse response = new LoginResponse(1L, "Ana Pérez", "ana@correo.com",
                Rol.ESTUDIANTE, "access", "refresh", 1800L);
        when(authService.registrar(any(RegistroRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre_completo":"Ana Pérez","email":"ana@correo.com","password":"Debil123","confirmacion":"Debil123"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.access_token").value("access"))
                .andExpect(jsonPath("$.refresh_token").value("refresh"));
    }

    @Test
    void registerConCorreoInvalidoDevuelve400EmailInvalido() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre_completo":"Ana Pérez","email":"correo-invalido","password":"Secreta123","confirmacion":"Secreta123"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("EMAIL_INVALIDO"))
                .andExpect(jsonPath("$.message").value("Ingresa un correo electrónico válido."));
    }

    @Test
    void registerConErrorInesperadoDevuelve500RegistroFallido() throws Exception {
        when(authService.registrar(any(RegistroRequest.class))).thenThrow(new RuntimeException("fallo"));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre_completo":"Ana Pérez","email":"ana@correo.com","password":"Secreta123","confirmacion":"Secreta123"}
                                """))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("REGISTRO_FALLIDO"))
                .andExpect(jsonPath("$.message").value("No pudimos completar el registro. Intenta nuevamente."));
    }

    @Test
    void loginConServicioNoDisponibleDevuelve503() throws Exception {
        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new DataAccessResourceFailureException("db down"));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"ana@correo.com","password":"Secreta123"}
                                """))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value("AUTH_NO_DISPONIBLE"))
                .andExpect(jsonPath("$.message").value("No se pudo conectar con el servidor. Intente de nuevo más tarde."));
    }

    @Test
    void loginConCorreoInvalidoDevuelve400EmailInvalido() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"correo-invalido","password":"Secreta123"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("EMAIL_INVALIDO"))
                .andExpect(jsonPath("$.message").value("Ingrese un correo electrónico válido."));
    }

    @Test
    void forgotPasswordDevuelve202YUsaIpDelHeader() throws Exception {
        String mensaje = "Te enviamos un enlace a tu correo para restablecer tu contraseña.";
        when(passwordResetService.solicitarRecuperacion("ana@correo.com", "200.1.2.3")).thenReturn(mensaje);

        mockMvc.perform(post("/api/v1/auth/forgot-password")
                        .header("X-Forwarded-For", "200.1.2.3, 10.0.0.1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ana@correo.com\"}"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.mensaje").value(mensaje));

        verify(passwordResetService).solicitarRecuperacion("ana@correo.com", "200.1.2.3");
    }

    @Test
    void forgotPasswordConCorreoInvalidoDevuelve400EmailInvalido() throws Exception {
        mockMvc.perform(post("/api/v1/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"correo-invalido\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("EMAIL_INVALIDO"))
                .andExpect(jsonPath("$.message").value("Ingresa un correo electrónico válido."));
    }

    @Test
    void forgotPasswordConRateLimitDevuelve429ConRetryAfter() throws Exception {
        when(passwordResetService.solicitarRecuperacion(anyString(), anyString()))
                .thenThrow(new TooManyRequestsException("RATE_LIMIT_EXCEDIDO",
                        "Demasiadas solicitudes. Intenta nuevamente más tarde.", List.of(), 60L));

        mockMvc.perform(post("/api/v1/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ana@correo.com\"}"))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().string("Retry-After", "60"))
                .andExpect(jsonPath("$.code").value("RATE_LIMIT_EXCEDIDO"))
                .andExpect(jsonPath("$.message").value("Demasiadas solicitudes. Intenta nuevamente más tarde."));
    }

    @Test
    void resetPasswordConTokenExpiradoDevuelve400() throws Exception {
        org.mockito.Mockito.doThrow(new BadRequestException("TOKEN_EXPIRADO",
                        "Este enlace ha expirado. Solicita uno nuevo."))
                .when(passwordResetService).restablecerPassword("token-vencido", "Nueva123!");

        mockMvc.perform(post("/api/v1/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"token":"token-vencido","password":"Nueva123!","confirmacion":"Nueva123!"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("TOKEN_EXPIRADO"))
                .andExpect(jsonPath("$.message").value("Este enlace ha expirado. Solicita uno nuevo."));
    }

    @Test
    void resetPasswordDevuelve204() throws Exception {
        mockMvc.perform(post("/api/v1/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"token":"token-valido","password":"Nueva123!","confirmacion":"Nueva123!"}
                                """))
                .andExpect(status().isNoContent());

        verify(passwordResetService).restablecerPassword("token-valido", "Nueva123!");
    }

    @Test
    void meDevuelveDatosDelUsuarioAutenticado() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNombreCompleto("Ana Pérez");
        usuario.setEmail("ana@correo.com");
        usuario.setPasswordHash("hash");
        usuario.setRol(Rol.ESTUDIANTE);
        usuario.setEstado(EstadoUsuario.ACTIVO);
        UsuarioPrincipal principal = new UsuarioPrincipal(usuario, LocalDateTime.now());
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                principal, null, principal.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);

        try {
            mockMvc.perform(get("/api/v1/usuarios/me"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.nombre_completo").value("Ana Pérez"))
                    .andExpect(jsonPath("$.email").value("ana@correo.com"))
                    .andExpect(jsonPath("$.rol").value("ESTUDIANTE"))
                    .andExpect(jsonPath("$.estado").value("ACTIVO"));
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
