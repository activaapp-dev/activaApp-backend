package com.activaapp.usuario.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Complete todos los campos.")
        @Email(message = "Ingrese un correo electrónico válido.")
        String email,

        @NotBlank(message = "Complete todos los campos.")
        String password
) {
}
