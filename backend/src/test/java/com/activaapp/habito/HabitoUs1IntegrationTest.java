package com.activaapp.habito;

import com.activaapp.habito.repository.HabitoProgramacionRepository;
import com.activaapp.habito.repository.HabitoRepository;
import com.activaapp.habito.repository.RegistroHabitoRepository;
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

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class HabitoUs1IntegrationTest {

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

    @Autowired
    private RegistroHabitoRepository registroHabitoRepository;

    @Autowired
    private HabitoProgramacionRepository habitoProgramacionRepository;

    @Autowired
    private HabitoRepository habitoRepository;

    private String accessToken;

    @BeforeEach
    void setUp() throws Exception {
        registroHabitoRepository.deleteAll();
        habitoProgramacionRepository.deleteAll();
        habitoRepository.deleteAll();
        refreshTokenRepository.deleteAll();
        usuarioRepository.deleteAll();

        Usuario usuario = new Usuario();
        usuario.setNombreCompleto("Ana Pérez");
        usuario.setEmail("ana@correo.com");
        usuario.setPasswordHash(passwordEncoder.encode("Secreta123"));
        usuario.setRol(Rol.ESTUDIANTE);
        usuario.setEstado(EstadoUsuario.ACTIVO);
        usuarioRepository.save(usuario);

        accessToken = login("ana@correo.com", "Secreta123").get("access_token").asText();
    }

    @Test
    void crearHabitoValidoRetorna201YMensaje() throws Exception {
        mockMvc.perform(post("/api/v1/habitos")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Caminar 20 min","categoria":"ACTIVIDAD_FISICA","frecuencia":"SEMANAL","dias_semana":"1,3,5","duracion_dias":30}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.mensaje").value("Hábito creado exitosamente."))
                .andExpect(jsonPath("$.habito.nombre").value("Caminar 20 min"))
                .andExpect(jsonPath("$.habito.categoria").value("ACTIVIDAD_FISICA"))
                .andExpect(jsonPath("$.habito.frecuencia").value("SEMANAL"))
                .andExpect(jsonPath("$.habito.dias_semana").value("1,3,5"))
                .andExpect(jsonPath("$.habito.duracion_dias").value(30))
                .andExpect(jsonPath("$.habito.activo").value(true))
                .andExpect(jsonPath("$.habito.cumplido_hoy").value(false));
    }

    @Test
    void crearHabitoConCampoObligatorioFaltanteRetorna400() throws Exception {
        mockMvc.perform(post("/api/v1/habitos")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"categoria":"ACTIVIDAD_FISICA","frecuencia":"DIARIA","dias_semana":"","duracion_dias":30}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDACION"));
    }

    @Test
    void crearHabitoDiarioConDiasRetornaFrecuenciaInvalida() throws Exception {
        mockMvc.perform(post("/api/v1/habitos")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Leer","categoria":"ESTUDIO","frecuencia":"DIARIA","dias_semana":"1,2","duracion_dias":10}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("FRECUENCIA_INVALIDA"));
    }

    @Test
    void crearHabitoSemanalConDiasInvalidosRetornaFrecuenciaInvalida() throws Exception {
        mockMvc.perform(post("/api/v1/habitos")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Correr","categoria":"ACTIVIDAD_FISICA","frecuencia":"SEMANAL","dias_semana":"3,1","duracion_dias":10}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("FRECUENCIA_INVALIDA"));
    }

    @Test
    void crearHabitoDuplicadoRetorna409ConMensajeExacto() throws Exception {
        crearHabito("Caminar 20 min");
        mockMvc.perform(post("/api/v1/habitos")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":" caminar 20 min ","categoria":"ACTIVIDAD_FISICA","frecuencia":"DIARIA","dias_semana":"","duracion_dias":30}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("HABITO_DUPLICADO"))
                .andExpect(jsonPath("$.message").value("Ya tienes un hábito con ese nombre."));
    }

    @Test
    void listarSinHabitosRetornaListaVacia() throws Exception {
        mockMvc.perform(get("/api/v1/habitos")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void listarHabitosActivosIncluyeCumplidoHoy() throws Exception {
        crearHabito("Leer 15 min");
        mockMvc.perform(get("/api/v1/habitos")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nombre").value("Leer 15 min"))
                .andExpect(jsonPath("$[0].activo").value(true))
                .andExpect(jsonPath("$[0].cumplido_hoy").value(false));
    }

    private void crearHabito(String nombre) throws Exception {
        mockMvc.perform(post("/api/v1/habitos")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new HabitoBody(nombre, "ACTIVIDAD_FISICA", "DIARIA", "", 30))))
                .andExpect(status().isCreated());
    }

    private JsonNode login(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginBody(email, password))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString());
    }

    private record LoginBody(String email, String password) {
    }

    private record HabitoBody(String nombre, String categoria, String frecuencia, String dias_semana, Integer duracion_dias) {
    }
}
