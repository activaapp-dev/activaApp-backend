package com.activaapp.habito;

import com.activaapp.habito.entity.Categoria;
import com.activaapp.habito.entity.Frecuencia;
import com.activaapp.habito.entity.Habito;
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

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class HabitoUs2IntegrationTest {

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

    @Autowired
    private Clock clock;

    private String accessToken;

    @BeforeEach
    void setUp() throws Exception {
        registroHabitoRepository.deleteAll();
        habitoProgramacionRepository.deleteAll();
        habitoRepository.deleteAll();
        refreshTokenRepository.deleteAll();
        usuarioRepository.deleteAll();

        crearUsuario("ana@correo.com", "Ana Pérez");
        accessToken = login("ana@correo.com", "Secreta123").get("access_token").asText();
    }

    @Test
    void marcarCumplidoCreaRegistroYRetorna200() throws Exception {
        Long habitoId = crearHabito("Leer 15 min");

        mockMvc.perform(put("/api/v1/habitos/{id}/registros/{fecha}", habitoId, LocalDate.now(clock))
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cumplido":true}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.habito_id").value(habitoId))
                .andExpect(jsonPath("$.fecha").value(LocalDate.now(clock).toString()))
                .andExpect(jsonPath("$.cumplido").value(true));

        assertThat(registroHabitoRepository.count()).isEqualTo(1);
    }

    @Test
    void marcarDeNuevoDesmarcaSinCrearSegundoRegistro() throws Exception {
        Long habitoId = crearHabito("Leer 15 min");
        LocalDate hoy = LocalDate.now(clock);

        registrar(habitoId, hoy, true);
        mockMvc.perform(put("/api/v1/habitos/{id}/registros/{fecha}", habitoId, hoy)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cumplido":false}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cumplido").value(false));

        assertThat(registroHabitoRepository.count()).isEqualTo(1);
        mockMvc.perform(get("/api/v1/habitos")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].cumplido_hoy").value(false));
    }

    @Test
    void registrarFechaPasadaDentroDeLaVentanaSeGuarda() throws Exception {
        Long habitoId = crearHabito("Leer 15 min");
        LocalDate fecha = LocalDate.now(clock).minusMonths(6);

        mockMvc.perform(put("/api/v1/habitos/{id}/registros/{fecha}", habitoId, fecha)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cumplido":true}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fecha").value(fecha.toString()))
                .andExpect(jsonPath("$.cumplido").value(true));
    }

    @Test
    void registrarFechaFueraDeLaVentanaRetorna400() throws Exception {
        Long habitoId = crearHabito("Leer 15 min");
        LocalDate fueraDeRango = LocalDate.now(clock).minusMonths(6).minusDays(1);

        mockMvc.perform(put("/api/v1/habitos/{id}/registros/{fecha}", habitoId, fueraDeRango)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cumplido":true}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("FECHA_FUERA_RANGO"));
    }

    @Test
    void registrarFechaFuturaRetorna400() throws Exception {
        Long habitoId = crearHabito("Leer 15 min");
        LocalDate manana = LocalDate.now(clock).plusDays(1);

        mockMvc.perform(put("/api/v1/habitos/{id}/registros/{fecha}", habitoId, manana)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cumplido":true}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("FECHA_FUERA_RANGO"));
    }

    @Test
    void registrarHabitoAjenoRetorna404() throws Exception {
        crearUsuario("otro@correo.com", "Otro Usuario");
        Usuario otro = usuarioRepository.findByEmail("otro@correo.com").orElseThrow();
        Habito ajeno = guardarHabito(otro, "Ajeno");

        mockMvc.perform(put("/api/v1/habitos/{id}/registros/{fecha}", ajeno.getId(), LocalDate.now(clock))
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cumplido":true}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void registrarHabitoEliminadoRetorna404() throws Exception {
        Long habitoId = crearHabito("Leer 15 min");
        Habito habito = habitoRepository.findById(habitoId).orElseThrow();
        habito.setActivo(false);
        habito.setEliminadoEn(LocalDateTime.now(clock));
        habitoRepository.save(habito);

        mockMvc.perform(put("/api/v1/habitos/{id}/registros/{fecha}", habitoId, LocalDate.now(clock))
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cumplido":true}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void registrarSinCuerpoRetorna400() throws Exception {
        Long habitoId = crearHabito("Leer 15 min");

        mockMvc.perform(put("/api/v1/habitos/{id}/registros/{fecha}", habitoId, LocalDate.now(clock))
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDACION"));
    }

    private void registrar(Long habitoId, LocalDate fecha, boolean cumplido) throws Exception {
        mockMvc.perform(put("/api/v1/habitos/{id}/registros/{fecha}", habitoId, fecha)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cumplido\":" + cumplido + "}"))
                .andExpect(status().isOk());
    }

    private Long crearHabito(String nombre) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/habitos")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new HabitoBody(nombre, "ACTIVIDAD_FISICA", "DIARIA", "", 30))))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString())
                .get("habito").get("id").asLong();
    }

    private Habito guardarHabito(Usuario usuario, String nombre) {
        Habito habito = new Habito();
        habito.setUsuario(usuario);
        habito.setNombre(nombre);
        habito.setNombreNormalizado(nombre.toLowerCase());
        habito.setCategoria(Categoria.ACTIVIDAD_FISICA);
        habito.setFrecuencia(Frecuencia.DIARIA);
        habito.setDiasSemana("");
        habito.setDuracionDias(30);
        habito.setActivo(true);
        return habitoRepository.save(habito);
    }

    private void crearUsuario(String email, String nombre) {
        Usuario usuario = new Usuario();
        usuario.setNombreCompleto(nombre);
        usuario.setEmail(email);
        usuario.setPasswordHash(passwordEncoder.encode("Secreta123"));
        usuario.setRol(Rol.ESTUDIANTE);
        usuario.setEstado(EstadoUsuario.ACTIVO);
        usuarioRepository.save(usuario);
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

    private record HabitoBody(String nombre, String categoria, String frecuencia, String dias_semana,
                              Integer duracion_dias) {
    }
}
