package com.activaapp.contenido.controller;

import com.activaapp.common.api.BadRequestException;
import com.activaapp.common.api.NotFoundException;
import com.activaapp.contenido.dto.ContenidoDetalle;
import com.activaapp.contenido.dto.ContenidoListado;
import com.activaapp.contenido.dto.ContenidoMotivacional;
import com.activaapp.contenido.dto.PaginaResponse;
import com.activaapp.contenido.service.ContenidoService;
import com.activaapp.contenido.service.ContenidoVistoService;
import com.activaapp.usuario.entity.EstadoUsuario;
import com.activaapp.usuario.entity.Rol;
import com.activaapp.usuario.entity.Usuario;
import com.activaapp.usuario.repository.RefreshTokenRepository;
import com.activaapp.usuario.repository.UsuarioRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ContenidoControllerTest {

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

    @MockBean
    private ContenidoService contenidoService;

    @MockBean
    private ContenidoVistoService contenidoVistoService;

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
    void listarDevuelveCamposEnSnakeCase() throws Exception {
        ContenidoListado item = new ContenidoListado(
                "1", "Hidratación", "Cuerpo", "tip", "alimentacion", "Alimentación", "OMS",
                Instant.parse("2026-11-10T10:00:00Z"));
        when(contenidoService.listar(eq("alimentacion"), eq("agua"), eq(0), eq(20)))
                .thenReturn(new PaginaResponse<>(List.of(item), 0, 20, 1, 1));

        mockMvc.perform(get("/api/v1/contenidos")
                        .header("Authorization", bearer())
                        .param("categoria_id", "alimentacion")
                        .param("q", "agua")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].categoria_id").value("alimentacion"))
                .andExpect(jsonPath("$.items[0].categoria_nombre").value("Alimentación"))
                .andExpect(jsonPath("$.items[0].publicado_en").exists())
                .andExpect(jsonPath("$.total_pages").value(1));

        verify(contenidoService).listar("alimentacion", "agua", 0, 20);
    }

    @Test
    void detalleDevuelveFuenteYTags() throws Exception {
        ContenidoDetalle detalle = new ContenidoDetalle(
                "1", "Hidratación", "Cuerpo completo", "tip", "alimentacion", "Alimentación", "OMS",
                Instant.parse("2026-11-10T10:00:00Z"), List.of("tag"), null);
        when(contenidoService.detalle("1")).thenReturn(detalle);

        mockMvc.perform(get("/api/v1/contenidos/1")
                        .header("Authorization", bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cuerpo").value("Cuerpo completo"))
                .andExpect(jsonPath("$.fuente").value("OMS"))
                .andExpect(jsonPath("$.tags[0]").value("tag"));
    }

    @Test
    void motivacionalUsaFechaBogota() throws Exception {
        when(contenidoService.motivacional(any(LocalDate.class)))
                .thenReturn(new ContenidoMotivacional("f1", "Constancia", "Mantén el ritmo.", null));

        mockMvc.perform(get("/api/v1/contenidos/motivacional")
                        .header("Authorization", bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("f1"))
                .andExpect(jsonPath("$.cuerpo").value("Mantén el ritmo."));

        ArgumentCaptor<LocalDate> captor = ArgumentCaptor.forClass(LocalDate.class);
        verify(contenidoService).motivacional(captor.capture());
        assertThat(captor.getValue()).isNotNull();
    }

    @Test
    void detalleInexistenteDevuelve404() throws Exception {
        when(contenidoService.detalle("oculto"))
                .thenThrow(new NotFoundException("El contenido no existe o no está disponible."));

        mockMvc.perform(get("/api/v1/contenidos/oculto")
                        .header("Authorization", bearer()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RECURSO_NO_ENCONTRADO"));
    }

    @Test
    void categoriaInvalidaDevuelve400() throws Exception {
        when(contenidoService.listar(isNull(), isNull(), eq(0), eq(20)))
                .thenThrow(new BadRequestException("CATEGORIA_INVALIDA", "La categoría indicada no existe."));

        mockMvc.perform(get("/api/v1/contenidos").header("Authorization", bearer()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("CATEGORIA_INVALIDA"));
    }

    @Test
    void mongoCaidoDevuelve503() throws Exception {
        when(contenidoService.listar(isNull(), isNull(), eq(0), eq(20)))
                .thenThrow(new DataRetrievalFailureException("Mongo no disponible"));

        mockMvc.perform(get("/api/v1/contenidos").header("Authorization", bearer()))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value("MONGO_NO_DISPONIBLE"));
    }

    @Test
    void marcarFavoritoDevuelve204() throws Exception {
        mockMvc.perform(put("/api/v1/contenidos/1/favorito")
                        .header("Authorization", bearer()))
                .andExpect(status().isNoContent());

        verify(contenidoVistoService).marcarFavorito(anyLong(), eq("1"));
    }

    @Test
    void desmarcarFavoritoDevuelve204() throws Exception {
        mockMvc.perform(delete("/api/v1/contenidos/1/favorito")
                        .header("Authorization", bearer()))
                .andExpect(status().isNoContent());

        verify(contenidoVistoService).desmarcarFavorito(anyLong(), eq("1"));
    }

    @Test
    void listarFavoritosDevuelvePaginaDelUsuario() throws Exception {
        when(contenidoVistoService.listarFavoritos(anyLong(), eq(0), eq(20)))
                .thenReturn(new PaginaResponse<>(List.of(), 0, 20, 0, 0));

        mockMvc.perform(get("/api/v1/contenidos/favoritos")
                        .header("Authorization", bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isArray())
                .andExpect(jsonPath("$.total_pages").value(0));
    }

    @Test
    void favoritoDeContenidoOcultoDevuelve404() throws Exception {
        doThrow(new NotFoundException("El contenido no existe o no está disponible."))
                .when(contenidoVistoService).marcarFavorito(anyLong(), eq("oculto"));

        mockMvc.perform(put("/api/v1/contenidos/oculto/favorito")
                        .header("Authorization", bearer()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RECURSO_NO_ENCONTRADO"));
    }

    @Test
    void marcarVistoDevuelve204() throws Exception {
        mockMvc.perform(put("/api/v1/contenidos/2/visto")
                        .header("Authorization", bearer()))
                .andExpect(status().isNoContent());

        verify(contenidoVistoService).marcarVisto(anyLong(), eq("2"));
    }

    @Test
    void desmarcarVistoDevuelve204() throws Exception {
        mockMvc.perform(delete("/api/v1/contenidos/2/visto")
                        .header("Authorization", bearer()))
                .andExpect(status().isNoContent());

        verify(contenidoVistoService).desmarcarVisto(anyLong(), eq("2"));
    }

    @Test
    void listarVistosDevuelvePaginaDelUsuario() throws Exception {
        when(contenidoVistoService.listarVistos(anyLong(), eq(0), eq(20)))
                .thenReturn(new PaginaResponse<>(List.of(), 0, 20, 0, 0));

        mockMvc.perform(get("/api/v1/contenidos/vistos")
                        .header("Authorization", bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isArray())
                .andExpect(jsonPath("$.total_pages").value(0));
    }

    @Test
    void vistoDeContenidoOcultoDevuelve404() throws Exception {
        doThrow(new NotFoundException("El contenido no existe o no está disponible."))
                .when(contenidoVistoService).marcarVisto(anyLong(), eq("oculto"));

        mockMvc.perform(put("/api/v1/contenidos/oculto/visto")
                        .header("Authorization", bearer()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RECURSO_NO_ENCONTRADO"));
    }

    @Test
    void estudianteNoPuedeAccederAdmin() throws Exception {
        mockMvc.perform(get("/api/v1/admin/contenidos")
                        .header("Authorization", bearer()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ACCESO_DENEGADO"));
    }

    private String bearer() throws Exception {
        JsonNode login = login();
        return "Bearer " + login.get("access_token").asText();
    }

    private JsonNode login() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginBody("ana@correo.com", "Secreta123"))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString());
    }

    private record LoginBody(String email, String password) {
    }
}
