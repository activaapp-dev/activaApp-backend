package com.activaapp.habito.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;

public record RegistroResponse(
        @JsonProperty("habito_id") Long habitoId,
        LocalDate fecha,
        boolean cumplido
) {
}
