package com.activaapp;

import com.activaapp.usuario.entity.EstadoUsuario;
import com.activaapp.usuario.entity.Rol;
import com.activaapp.usuario.entity.Usuario;
import com.activaapp.usuario.repository.RefreshTokenRepository;
import com.activaapp.usuario.repository.UsuarioRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class F0AuthFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        refreshTokenRepository.deleteAll();
        usuarioRepository.deleteAll();

        Usuario usuario = new Usuario();
        usuario.setNombreCompleto("Ana Pérez");
        usuario.setEmail("ana@correo.com");
        usuario.setPasswordHash(passwordEncoder.encode("Secreta123"));
        usuario.setRol(Rol.ESTUDIANTE);
        usuario.setEstado(EstadoUsuario.ACTIVO);
        usuarioRepository.save(usuario);
    }

    @Test
    void loginSuccessAndMe() throws Exception {
        JsonNode login = login("ana@correo.com", "Secreta123", 200);

        mockMvc.perform(get("/api/v1/usuarios/me")
                        .header("Authorization", "Bearer " + login.get("access_token").asText()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ana@correo.com"))
                .andExpect(jsonPath("$.rol").value("ESTUDIANTE"));
    }

    @Test
    void loginConCorreoInvalidoDevuelve400MensajeExacto() throws Exception {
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
    void loginWithInvalidCredentialsReturns401() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"ana@correo.com","password":"incorrecta"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("CREDENCIALES_INVALIDAS"))
                .andExpect(jsonPath("$.message").value("Usuario o contraseña inválidos."));
    }

    @Test
    void blocksAccountAfterFiveFailures() throws Exception {
        for (int i = 1; i <= 4; i++) {
            login("ana@correo.com", "incorrecta", 401);
        }
        login("ana@correo.com", "incorrecta", 429);
        login("ana@correo.com", "Secreta123", 429);
    }

    @Test
    void cuentaSeDesbloqueaDespuesDeQuinceMinutos() throws Exception {
        for (int i = 1; i <= 4; i++) {
            login("ana@correo.com", "incorrecta", 401);
        }
        JsonNode error = login("ana@correo.com", "incorrecta", 429);
        assertEquals("CUENTA_BLOQUEADA", error.get("code").asText());
        assertEquals("Demasiados intentos fallidos. Intente de nuevo en 15 minutos.",
                error.get("message").asText());
        login("ana@correo.com", "Secreta123", 429);

        Usuario usuario = usuarioRepository.findByEmail("ana@correo.com").orElseThrow();
        assertNotNull(usuario.getBloqueadoHasta());
        usuario.setBloqueadoHasta(LocalDateTime.now().minusMinutes(1));
        usuarioRepository.save(usuario);

        login("ana@correo.com", "Secreta123", 200);

        Usuario desbloqueado = usuarioRepository.findByEmail("ana@correo.com").orElseThrow();
        assertNull(desbloqueado.getBloqueadoHasta());
        assertEquals(0, desbloqueado.getIntentosFallidos());
    }

    @Test
    void refreshRotatesAndLogoutRevokes() throws Exception {
        JsonNode login = login("ana@correo.com", "Secreta123", 200);
        String oldRefresh = login.get("refresh_token").asText();

        MvcResult refreshed = mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refresh_token\":\"" + oldRefresh + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode tokens = objectMapper.readTree(refreshed.getResponse().getContentAsString());
        String newRefresh = tokens.get("refresh_token").asText();

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refresh_token\":\"" + oldRefresh + "\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("TOKEN_INVALIDO"));

        mockMvc.perform(post("/api/v1/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refresh_token\":\"" + newRefresh + "\"}"))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refresh_token\":\"" + newRefresh + "\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void refreshFailsWhenAccountIsBlocked() throws Exception {
        JsonNode login = login("ana@correo.com", "Secreta123", 200);
        String refreshToken = login.get("refresh_token").asText();

        for (int i = 1; i <= 4; i++) {
            login("ana@correo.com", "incorrecta", 401);
        }
        login("ana@correo.com", "incorrecta", 429);

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refresh_token\":\"" + refreshToken + "\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("SESION_INVALIDA"));
    }

    @Test
    void openApiIsPublic() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("ActivaApp API"));
    }

    @Test
    void healthIsPublic() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void corsPreflightAllowsFrontendOrigin() throws Exception {
        mockMvc.perform(options("/api/v1/auth/login")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
    }

    @Test
    void meWithoutTokenReturns401() throws Exception {
        mockMvc.perform(get("/api/v1/usuarios/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("NO_AUTENTICADO"));
    }

    @Test
    void blankLoginFieldsReturnValidationMessage() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"","password":""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDACION"))
                .andExpect(jsonPath("$.message").value("Complete todos los campos."));
    }

    @Test
    void registroNormalizaCorreoYPermiteLogin() throws Exception {
        MvcResult registrado = registro("  Nueva@Correo.com  ", 201);

        JsonNode respuesta = objectMapper.readTree(registrado.getResponse().getContentAsString());
        assertEquals("nueva@correo.com", respuesta.get("email").asText());
        assertTrue(usuarioRepository.findByEmail("nueva@correo.com").isPresent());

        login("NUEVA@CORREO.COM", "Secreta123", 200);
    }

    @Test
    void registroConCorreoDuplicadoCaseInsensitiveDevuelve409() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre_completo":"Ana Duplicada","email":"ANA@CORREO.COM","password":"Secreta123","confirmacion":"Secreta123"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("EMAIL_YA_EXISTE"))
                .andExpect(jsonPath("$.message").value("Este correo ya tiene una cuenta registrada."));
    }

    @Test
    void registroDobleEnvioCreaUnaCuentaYUnaSesion() throws Exception {
        registro("nueva@correo.com", 201);
        registro("nueva@correo.com", 409);

        assertEquals(2L, usuarioRepository.count());
        assertEquals(1L, refreshTokenRepository.count());
    }

    private MvcResult registro(String email, int expectedStatus) throws Exception {
        return mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre_completo":"Nueva Persona","email":"%s","password":"Secreta123","confirmacion":"Secreta123"}
                                """.formatted(email)))
                .andExpect(status().is(expectedStatus))
                .andReturn();
    }

    private JsonNode login(String email, String password, int expectedStatus) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginBody(email, password))))
                .andExpect(status().is(expectedStatus))
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString());
    }

    private record LoginBody(String email, String password) {
    }
}
