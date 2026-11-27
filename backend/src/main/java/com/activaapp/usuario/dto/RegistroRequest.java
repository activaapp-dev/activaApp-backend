package com.activaapp.usuario.dto;

import com.activaapp.usuario.validation.PasswordConfirmacion;
import com.activaapp.usuario.validation.PasswordConfirmacionValida;
import com.activaapp.usuario.validation.PasswordValida;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@PasswordConfirmacionValida
public record RegistroRequest(
        @NotBlank(message = "Este campo es obligatorio.")
        @Size(max = 150, message = "El nombre no puede superar los 150 caracteres.")
        @JsonProperty("nombre_completo") String nombreCompleto,

        @NotBlank(message = "Este campo es obligatorio.")
        @Email(message = "Ingresa un correo electrónico válido.")
        @Size(max = 254, message = "Ingresa un correo electrónico válido.")
        String email,

        @NotBlank(message = "Este campo es obligatorio.")
        @PasswordValida
        String password,

        @NotBlank(message = "Este campo es obligatorio.")
        String confirmacion
) implements PasswordConfirmacion {
    public RegistroRequest {
        email = email == null ? null : email.trim();
    }
}
