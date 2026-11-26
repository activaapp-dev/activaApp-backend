package com.activaapp.usuario.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "Complete todos los campos.")
        @Email(message = "Ingrese un correo electrónico válido.")
        @Size(max = 254, message = "Ingrese un correo electrónico válido.")
        String email,

        @NotBlank(message = "Complete todos los campos.")
        String password
) {
}
