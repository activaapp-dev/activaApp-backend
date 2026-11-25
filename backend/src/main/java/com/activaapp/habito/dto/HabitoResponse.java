package com.activaapp.habito.dto;

import com.activaapp.habito.entity.Categoria;
import com.activaapp.habito.entity.Frecuencia;
import com.fasterxml.jackson.annotation.JsonProperty;

public record HabitoResponse(
        Long id,
        String nombre,
        Categoria categoria,
        Frecuencia frecuencia,
        @JsonProperty("dias_semana") String diasSemana,
        @JsonProperty("duracion_dias") Integer duracionDias,
        boolean activo,
        @JsonProperty("cumplido_hoy") boolean cumplidoHoy
) {
}
