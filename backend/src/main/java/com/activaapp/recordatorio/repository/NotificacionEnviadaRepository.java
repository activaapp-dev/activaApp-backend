package com.activaapp.recordatorio.repository;

import com.activaapp.recordatorio.entity.EstadoNotificacion;
import com.activaapp.recordatorio.entity.NotificacionEnviada;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface NotificacionEnviadaRepository extends JpaRepository<NotificacionEnviada, Long> {

    long countByUsuarioIdAndEstadoAndEnviadaEnBetween(
            Long usuarioId, EstadoNotificacion estado, LocalDateTime desde, LocalDateTime hasta);

    List<NotificacionEnviada> findByUsuarioIdAndEnviadaEnBetweenOrderByEnviadaEnDesc(
            Long usuarioId, LocalDateTime desde, LocalDateTime hasta);
}
