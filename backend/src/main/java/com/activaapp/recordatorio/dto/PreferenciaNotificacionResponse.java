package com.activaapp.recordatorio.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PreferenciaNotificacionResponse(
        @JsonProperty("notificaciones_activas") boolean notificacionesActivas,
        @JsonProperty("limite_diario") int limiteDiario
) {
}
