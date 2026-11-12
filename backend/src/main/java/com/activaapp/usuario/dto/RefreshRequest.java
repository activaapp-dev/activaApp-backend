package com.activaapp.usuario.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public record RefreshRequest(
        @NotBlank(message = "El token es obligatorio.")
        @JsonProperty("refresh_token")
        String refreshToken
) {
}
