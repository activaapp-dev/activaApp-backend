package com.activaapp.usuario.controller;

import com.activaapp.common.security.JwtService;
import com.activaapp.common.security.UsuarioDetailsService;
import com.activaapp.common.security.UsuarioPrincipal;
import com.activaapp.usuario.entity.EstadoUsuario;
import com.activaapp.usuario.entity.Rol;
import com.activaapp.usuario.entity.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = UsuarioController.class)
@AutoConfigureMockMvc(addFilters = false)
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private UsuarioDetailsService usuarioDetailsService;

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