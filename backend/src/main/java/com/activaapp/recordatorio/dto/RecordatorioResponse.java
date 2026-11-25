package com.activaapp.recordatorio.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RecordatorioResponse(
        Long id,
        @JsonProperty("habito_id") Long habitoId,
        String mensaje,
        String hora,
        @JsonProperty("dias_semana") String diasSemana,
        boolean activo
) {
}
