package com.activaapp.recordatorio.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CrearRecordatorioRequest(
        @NotNull(message = "Este campo es obligatorio.")
        @JsonProperty("habito_id") Long habitoId,

        @NotBlank(message = "Este campo es obligatorio.")
        @Size(max = 140, message = "El mensaje no puede superar los 140 caracteres.")
        String mensaje,

        @NotBlank(message = "Este campo es obligatorio.")
        @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$",
                message = "Ingresa una hora válida en formato HH:MM.")
        String hora,

        @NotBlank(message = "Selecciona al menos un día.")
        @Pattern(regexp = "^[1-7](,[1-7])*$",
                message = "Selecciona al menos un día.")
        @JsonProperty("dias_semana") String diasSemana,

        Boolean activo
) {
}
