package com.activaapp.usuario.dto;

import com.activaapp.usuario.entity.EstadoUsuario;
import com.activaapp.usuario.entity.Rol;
import com.fasterxml.jackson.annotation.JsonProperty;

public record UsuarioResponse(
        Long id,
        @JsonProperty("nombre_completo") String nombreCompleto,
        String email,
        Rol rol,
        EstadoUsuario estado
) {
}
