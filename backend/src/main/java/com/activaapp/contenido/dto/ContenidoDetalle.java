package com.activaapp.contenido.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;

public record ContenidoDetalle(
        String id,
        String titulo,
        String cuerpo,
        String tipo,
        @JsonProperty("categoria_id") String categoriaId,
        @JsonProperty("categoria_nombre") String categoriaNombre,
        String fuente,
        @JsonProperty("publicado_en") Instant publicadoEn,
        List<String> tags,
        @JsonProperty("url_media") String urlMedia
) {
}
