package com.activaapp.contenido.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "contenido_visto")
@IdClass(ContenidoVistoId.class)
public class ContenidoVisto {

    @Id
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Id
    @Column(name = "contenido_id", nullable = false, length = 24)
    private String contenidoId;

    @Column(name = "visto_en")
    private LocalDateTime vistoEn;

    @Column(name = "favorito", nullable = false)
    private boolean favorito;

    @Column(name = "favorito_en")
    private LocalDateTime favoritoEn;

    public ContenidoVisto() {
    }

    public ContenidoVisto(Long usuarioId, String contenidoId) {
        this.usuarioId = usuarioId;
        this.contenidoId = contenidoId;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public String getContenidoId() {
        return contenidoId;
    }

    public LocalDateTime getVistoEn() {
        return vistoEn;
    }

    public void setVistoEn(LocalDateTime vistoEn) {
        this.vistoEn = vistoEn;
    }

    public boolean isFavorito() {
        return favorito;
    }

    public void setFavorito(boolean favorito) {
        this.favorito = favorito;
    }

    public LocalDateTime getFavoritoEn() {
        return favoritoEn;
    }

    public void setFavoritoEn(LocalDateTime favoritoEn) {
        this.favoritoEn = favoritoEn;
    }
}
