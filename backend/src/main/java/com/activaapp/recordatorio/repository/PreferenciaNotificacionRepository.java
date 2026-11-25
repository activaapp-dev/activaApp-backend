package com.activaapp.recordatorio.repository;

import com.activaapp.recordatorio.entity.PreferenciaNotificacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PreferenciaNotificacionRepository extends JpaRepository<PreferenciaNotificacion, Long> {

    Optional<PreferenciaNotificacion> findByUsuarioId(Long usuarioId);
}
