package com.activaapp.habito.dto;

import com.activaapp.habito.entity.Categoria;
import com.activaapp.habito.entity.Frecuencia;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record HabitoRequest(
        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 120, message = "El nombre no debe superar 120 caracteres.")
        String nombre,

        @NotNull(message = "La categoría es obligatoria.")
        Categoria categoria,

        @NotNull(message = "La frecuencia es obligatoria.")
        Frecuencia frecuencia,

        @JsonProperty("dias_semana")
        String diasSemana,

        @JsonProperty("duracion_dias")
        @Positive(message = "La duración debe ser mayor a 0.")
        Integer duracionDias
) {
}
