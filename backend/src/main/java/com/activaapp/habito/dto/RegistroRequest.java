package com.activaapp.habito.dto;

import jakarta.validation.constraints.NotNull;

public record RegistroRequest(
        @NotNull(message = "El campo cumplido es obligatorio.")
        Boolean cumplido
) {
}
