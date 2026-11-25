package com.activaapp.recordatorio.dto;

import jakarta.validation.constraints.NotNull;

public record ActualizarEstadoRecordatorioRequest(
        @NotNull(message = "Este campo es obligatorio.")
        Boolean activo
) {
}
