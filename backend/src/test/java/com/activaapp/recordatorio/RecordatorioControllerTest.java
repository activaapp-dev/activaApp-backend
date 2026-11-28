package com.activaapp.recordatorio;

import com.fasterxml.jackson.databind.JsonNode;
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

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RecordatorioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private Long habitoId;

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
                "INSERT INTO usuarios (nombre_completo, email, password_hash, rol, estado, intentos_fallidos, created_at, updated_at) "
                        + "VALUES (?, ?, ?, 'ESTUDIANTE', 'ACTIVO', 0, NOW(), NOW())",
                "Ana Pérez", "ana@correo.com", passwordEncoder.encode("Secreta123"));

        Long usuarioId = jdbcTemplate.queryForObject("SELECT id FROM usuarios WHERE email = ?", Long.class,
                "ana@correo.com");
        jdbcTemplate.update(
                "INSERT INTO habitos (usuario_id, nombre, nombre_normalizado, categoria, frecuencia, activo, created_at, updated_at) "
                        + "VALUES (?, ?, ?, 'SALUD', 'DIARIA', TRUE, NOW(), NOW())",
                usuarioId, "Leer", "leer");
        habitoId = jdbcTemplate.queryForObject("SELECT id FROM habitos WHERE usuario_id = ?", Long.class, usuarioId);
    }

    @Test
    void creaListaActualizaYEliminaRecordatorio() throws Exception {
        String token = login();

        MvcResult creado = mockMvc.perform(post("/api/v1/recordatorios")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"habito_id":%d,"mensaje":"Hora de leer","hora":"08:30","dias_semana":"1,3,5","activo":true}
                                """.formatted(habitoId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.habito_id").value(habitoId))
                .andExpect(jsonPath("$.mensaje").value("Hora de leer"))
                .andExpect(jsonPath("$.hora").value("08:30"))
                .andExpect(jsonPath("$.dias_semana").value("1,3,5"))
                .andReturn();

        long id = objectMapper.readTree(creado.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/v1/recordatorios")
                        .header("Authorization", "Bearer " + token)
                        .param("habito_id", habitoId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id));

        mockMvc.perform(put("/api/v1/recordatorios/" + id)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"habito_id":%d,"mensaje":"Sigue leyendo","hora":"09:00","dias_semana":"2,4","activo":true}
                                """.formatted(habitoId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("Sigue leyendo"));

        mockMvc.perform(patch("/api/v1/recordatorios/" + id + "/estado")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"activo\":false}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/recordatorios")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].activo").value(false));

        mockMvc.perform(delete("/api/v1/recordatorios/" + id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
    }

    @Test
    void validaMensajesDelContrato() throws Exception {
        String token = login();

        mockMvc.perform(post("/api/v1/recordatorios")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"habito_id":%d,"mensaje":"Hora de leer","hora":"25:30","dias_semana":"1","activo":true}
                                """.formatted(habitoId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Ingresa una hora válida en formato HH:MM."));

        mockMvc.perform(post("/api/v1/recordatorios")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"habito_id":%d,"mensaje":"Hora de leer","hora":"08:30","dias_semana":"","activo":true}
                                """.formatted(habitoId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Selecciona al menos un día."));
    }

    @Test
    void gestionaPreferenciasYTogglesDeHabito() throws Exception {
        String token = login();

        mockMvc.perform(get("/api/v1/recordatorios/preferencias")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notificaciones_activas").value(true))
                .andExpect(jsonPath("$.limite_diario").value(5));

        mockMvc.perform(put("/api/v1/recordatorios/preferencias")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"notificaciones_activas\":false,\"limite_diario\":8}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notificaciones_activas").value(false))
                .andExpect(jsonPath("$.limite_diario").value(8));

        mockMvc.perform(put("/api/v1/recordatorios/preferencias")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"limite_diario\":11}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El límite debe estar entre 1 y 10."));

        mockMvc.perform(patch("/api/v1/recordatorios/habitos/" + habitoId + "/estado")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"activa\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.habito_id").value(habitoId))
                .andExpect(jsonPath("$.activa").value(false));
    }

    @Test
    void consultaHistorialDelUsuario() throws Exception {
        String token = login();
        Long usuarioId = jdbcTemplate.queryForObject("SELECT id FROM usuarios WHERE email = ?", Long.class,
                "ana@correo.com");
        jdbcTemplate.update(
                "INSERT INTO notificaciones_enviadas (usuario_id, tipo, estado, enviada_en) "
                        + "VALUES (?, 'RECORDATORIO', 'ENVIADA', NOW())",
                usuarioId);

        String hasta = LocalDateTime.now().plusMinutes(1).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        String desde = LocalDateTime.now().minusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        mockMvc.perform(get("/api/v1/recordatorios/historial")
                        .header("Authorization", "Bearer " + token)
                        .param("desde", desde)
                        .param("hasta", hasta))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].estado").value("ENVIADA"));
    }

    private String login() throws Exception {
        MvcResult resultado = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"ana@correo.com","password":"Secreta123"}
                                """))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode cuerpo = objectMapper.readTree(resultado.getResponse().getContentAsString());
        return cuerpo.get("access_token").asText();
    }
}
