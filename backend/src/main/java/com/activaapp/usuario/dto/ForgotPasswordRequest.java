package com.activaapp.usuario.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ForgotPasswordRequest(
        @NotBlank(message = "Ingresa un correo electrónico válido.")
        @Email(message = "Ingresa un correo electrónico válido.")
        @Size(max = 254, message = "Ingresa un correo electrónico válido.")
        String email
) {
}
