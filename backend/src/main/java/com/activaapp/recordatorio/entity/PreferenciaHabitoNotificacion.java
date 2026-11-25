package com.activaapp.recordatorio.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "preferencias_habito_notificacion")
public class PreferenciaHabitoNotificacion {

    @Id
    @Column(name = "habito_id")
    private Long habitoId;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(name = "activa", nullable = false)
    private boolean activa = true;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public Long getHabitoId() {
        return habitoId;
    }

    public void setHabitoId(Long habitoId) {
        this.habitoId = habitoId;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
