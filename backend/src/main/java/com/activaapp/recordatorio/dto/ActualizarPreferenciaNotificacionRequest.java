package com.activaapp.recordatorio.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record ActualizarPreferenciaNotificacionRequest(
        @JsonProperty("notificaciones_activas") Boolean notificacionesActivas,

        @Min(value = 1, message = "El límite debe estar entre 1 y 10.")
        @Max(value = 10, message = "El límite debe estar entre 1 y 10.")
        @JsonProperty("limite_diario") Integer limiteDiario
) {
}
