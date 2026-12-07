package com.activaapp.contenido.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record PaginaResponse<T>(
        List<T> items,
        int page,
        int size,
        long total,
        @JsonProperty("total_pages") int totalPages
) {
}
