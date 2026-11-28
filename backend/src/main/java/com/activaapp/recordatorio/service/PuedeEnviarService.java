package com.activaapp.recordatorio.service;

import com.activaapp.recordatorio.entity.EstadoNotificacion;
import com.activaapp.recordatorio.entity.MotivoNotificacion;
import com.activaapp.recordatorio.entity.PreferenciaHabitoNotificacion;
import com.activaapp.recordatorio.entity.PreferenciaNotificacion;
import com.activaapp.recordatorio.repository.NotificacionEnviadaRepository;
import com.activaapp.recordatorio.repository.PreferenciaHabitoNotificacionRepository;
import com.activaapp.recordatorio.repository.PreferenciaNotificacionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Service
public class PuedeEnviarService {

    private static final ZoneId ZONA_BOGOTA = ZoneId.of("America/Bogota");

    private final PreferenciaNotificacionRepository preferenciaRepository;
    private final PreferenciaHabitoNotificacionRepository preferenciaHabitoRepository;
    private final NotificacionEnviadaRepository notificacionRepository;

    public PuedeEnviarService(PreferenciaNotificacionRepository preferenciaRepository,
                              PreferenciaHabitoNotificacionRepository preferenciaHabitoRepository,
                              NotificacionEnviadaRepository notificacionRepository) {
        this.preferenciaRepository = preferenciaRepository;
        this.preferenciaHabitoRepository = preferenciaHabitoRepository;
        this.notificacionRepository = notificacionRepository;
    }

    @Transactional(readOnly = true)
    public EnvioDecision puedeEnviar(Long usuarioId, Long habitoId, Long recordatorioId) {
        PreferenciaNotificacion global = preferenciaRepository.findByUsuarioId(usuarioId)
                .orElseGet(() -> new PreferenciaNotificacion());
        if (!global.isNotificacionesActivas()) {
            return new EnvioDecision(false, MotivoNotificacion.GLOBAL_OFF);
        }

        PreferenciaHabitoNotificacion habito = preferenciaHabitoRepository
                .findByHabitoIdAndUsuarioId(habitoId, usuarioId)
                .orElseGet(() -> new PreferenciaHabitoNotificacion());
        if (!habito.isActiva()) {
            return new EnvioDecision(false, MotivoNotificacion.HABITO_OFF);
        }

        int limite = global.getLimiteDiario();
        LocalDate hoy = LocalDate.now(ZONA_BOGOTA);
        LocalDateTime inicio = hoy.atStartOfDay();
        LocalDateTime fin = hoy.plusDays(1).atStartOfDay();
        long enviadasHoy = notificacionRepository.countByUsuarioIdAndEstadoAndEnviadaEnBetween(
                usuarioId, EstadoNotificacion.ENVIADA, inicio, fin);
        if (enviadasHoy >= limite) {
            return new EnvioDecision(false, MotivoNotificacion.LIMITE);
        }

        return new EnvioDecision(true, null);
    }

    public record EnvioDecision(boolean permitido, MotivoNotificacion motivo) {
    }
}
