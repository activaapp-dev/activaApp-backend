package com.activaapp.usuario.dto;

import com.activaapp.usuario.entity.Rol;
import com.fasterxml.jackson.annotation.JsonProperty;

public record LoginResponse(
        Long id,
        @JsonProperty("nombre_completo") String nombreCompleto,
        String email,
        Rol rol,
        @JsonProperty("access_token") String accessToken,
        @JsonProperty("refresh_token") String refreshToken,
        @JsonProperty("expires_in") long expiresIn
) {
}
