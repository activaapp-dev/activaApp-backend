package com.activaapp.usuario.controller;

import com.activaapp.common.security.UsuarioPrincipal;
import com.activaapp.usuario.dto.UsuarioResponse;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/usuarios")
public class UsuarioController {

    @GetMapping("/me")
    public UsuarioResponse me(@AuthenticationPrincipal UsuarioPrincipal principal) {
        return new UsuarioResponse(principal.getId(), principal.getNombreCompleto(),
                principal.getUsername(), principal.getRol(), principal.getEstado());
    }
}
