package com.activaapp.recordatorio.dto;

import jakarta.validation.constraints.NotNull;

public record ActualizarEstadoHabitoRequest(
        @NotNull(message = "Este campo es obligatorio.")
        Boolean activa
) {
}
