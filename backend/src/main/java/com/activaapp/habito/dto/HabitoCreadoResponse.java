package com.activaapp.habito.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record HabitoCreadoResponse(
        String mensaje,
        @JsonProperty("habito") HabitoResponse habito
) {
}
