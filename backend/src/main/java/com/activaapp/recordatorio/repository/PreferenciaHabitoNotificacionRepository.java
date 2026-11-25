package com.activaapp.recordatorio.repository;

import com.activaapp.recordatorio.entity.PreferenciaHabitoNotificacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PreferenciaHabitoNotificacionRepository
        extends JpaRepository<PreferenciaHabitoNotificacion, Long> {

    Optional<PreferenciaHabitoNotificacion> findByHabitoIdAndUsuarioId(Long habitoId, Long usuarioId);
}
