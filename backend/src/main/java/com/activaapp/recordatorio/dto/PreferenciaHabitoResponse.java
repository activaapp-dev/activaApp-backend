package com.activaapp.recordatorio.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PreferenciaHabitoResponse(
        @JsonProperty("habito_id") Long habitoId,
        boolean activa
) {
}
