package com.activaapp.usuario.dto;

import com.activaapp.usuario.validation.PasswordConfirmacion;
import com.activaapp.usuario.validation.PasswordConfirmacionValida;
import com.activaapp.usuario.validation.PasswordValida;
import jakarta.validation.constraints.NotBlank;

@PasswordConfirmacionValida
public record ResetPasswordRequest(
        @NotBlank(message = "Este campo es obligatorio.")
        String token,

        @NotBlank(message = "Este campo es obligatorio.")
        @PasswordValida
        String password,

        @NotBlank(message = "Este campo es obligatorio.")
        String confirmacion
) implements PasswordConfirmacion {
}
