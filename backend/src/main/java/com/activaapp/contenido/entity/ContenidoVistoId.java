package com.activaapp.contenido.entity;

import java.io.Serializable;
import java.util.Objects;

public class ContenidoVistoId implements Serializable {

    private Long usuarioId;
    private String contenidoId;

    public ContenidoVistoId() {
    }

    public ContenidoVistoId(Long usuarioId, String contenidoId) {
        this.usuarioId = usuarioId;
        this.contenidoId = contenidoId;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getContenidoId() {
        return contenidoId;
    }

    public void setContenidoId(String contenidoId) {
        this.contenidoId = contenidoId;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ContenidoVistoId that)) {
            return false;
        }
        return Objects.equals(usuarioId, that.usuarioId)
                && Objects.equals(contenidoId, that.contenidoId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(usuarioId, contenidoId);
    }
}
