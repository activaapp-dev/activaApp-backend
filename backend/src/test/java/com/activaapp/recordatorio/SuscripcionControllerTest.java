package com.activaapp.recordatorio;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SuscripcionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DELETE FROM refresh_tokens");
        jdbcTemplate.update("DELETE FROM notificaciones_enviadas");
        jdbcTemplate.update("DELETE FROM push_subscriptions");
        jdbcTemplate.update("DELETE FROM preferencias_habito_notificacion");
        jdbcTemplate.update("DELETE FROM preferencias_notificacion");
        jdbcTemplate.update("DELETE FROM recordatorios");
        jdbcTemplate.update("DELETE FROM habitos");
        jdbcTemplate.update("DELETE FROM usuarios");

        jdbcTemplate.update(
                "INSERT INTO usuarios (nombre_completo, email, password_hash, rol, estado, intentos_fallidos, created_at, updated_at) " +
                        "VALUES (?, ?, ?, 'ESTUDIANTE', 'ACTIVO', 0, NOW(), NOW())",
                "Ana Pérez", "ana@correo.com", passwordEncoder.encode("Secreta123"));
    }

    @Test
    void crearSuscripcion() throws Exception {
        String token = login();

        mockMvc.perform(post("/api/v1/recordatorios/push-subscription")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"endpoint":"https://push.example/1","p256dh":"clave","auth":"secreto"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    void suscripcionRequiereAutenticacion() throws Exception {
        mockMvc.perform(post("/api/v1/recordatorios/push-subscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"endpoint":"https://push.example/1","p256dh":"clave","auth":"secreto"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    private String login() throws Exception {
        MvcResult resultado = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"ana@correo.com","password":"Secreta123"}
                                """))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(resultado.getResponse().getContentAsString())
                .get("access_token").asText();
    }
}
