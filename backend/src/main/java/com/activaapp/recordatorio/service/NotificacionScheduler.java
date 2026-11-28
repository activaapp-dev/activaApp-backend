package com.activaapp.recordatorio.service;

import com.activaapp.recordatorio.entity.MotivoNotificacion;
import com.activaapp.recordatorio.entity.PushSubscription;
import com.activaapp.recordatorio.entity.Recordatorio;
import com.activaapp.recordatorio.repository.PushSubscriptionRepository;
import com.activaapp.recordatorio.repository.RecordatorioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class NotificacionScheduler {

    private static final Logger log = LoggerFactory.getLogger(NotificacionScheduler.class);

    private final RecordatorioRepository recordatorioRepository;
    private final PushSubscriptionRepository suscripcionRepository;
    private final PuedeEnviarService puedeEnviarService;
    private final PushService pushService;
    private final BitacoraNotificacionService bitacora;
    private final JdbcTemplate jdbcTemplate;
    private final Clock clock;

    public NotificacionScheduler(RecordatorioRepository recordatorioRepository,
                                 PushSubscriptionRepository suscripcionRepository,
                                 PuedeEnviarService puedeEnviarService,
                                 PushService pushService,
                                 BitacoraNotificacionService bitacora,
                                 JdbcTemplate jdbcTemplate,
                                 Clock clock) {
        this.recordatorioRepository = recordatorioRepository;
        this.suscripcionRepository = suscripcionRepository;
        this.puedeEnviarService = puedeEnviarService;
        this.pushService = pushService;
        this.bitacora = bitacora;
        this.jdbcTemplate = jdbcTemplate;
        this.clock = clock;
    }

    @Scheduled(cron = "0 * * * * *", zone = "America/Bogota")
    public void ejecutar() {
        procesar(LocalDateTime.now(clock));
    }

    @Transactional
    public void procesar(LocalDateTime ahora) {
        LocalTime minuto = ahora.toLocalTime().truncatedTo(ChronoUnit.MINUTES);
        int dia = ahora.getDayOfWeek().getValue();
        Set<String> atendidos = new HashSet<>();

        for (Recordatorio recordatorio : recordatorioRepository.findByActivoTrueOrderByHoraAscIdAsc()) {
            if (!recordatorio.getHora().truncatedTo(ChronoUnit.MINUTES).equals(minuto)) {
                continue;
            }
            if (!contieneDia(recordatorio.getDiasSemana(), dia)) {
                continue;
            }
            String clave = recordatorio.getId() + "@" + minuto;
            if (!atendidos.add(clave)) {
                continue;
            }
            atender(recordatorio, ahora);
        }
    }

    private void atender(Recordatorio recordatorio, LocalDateTime ahora) {
        HabitoInfo habito = obtenerHabito(recordatorio.getHabitoId());
        if (habito == null || !habito.usuarioId().equals(recordatorio.getUsuarioId())
                || !habito.activo() || habito.eliminadoEn() != null) {
            bitacora.registrarOmision(recordatorio.getUsuarioId(), recordatorio.getId(),
                    MotivoNotificacion.HABITO_OFF, ahora);
            return;
        }

        PuedeEnviarService.EnvioDecision decision = puedeEnviarService.puedeEnviar(
                recordatorio.getUsuarioId(), recordatorio.getHabitoId(), recordatorio.getId());
        if (!decision.permitido()) {
            bitacora.registrarOmision(recordatorio.getUsuarioId(), recordatorio.getId(),
                    decision.motivo(), ahora);
            return;
        }

        List<PushSubscription> suscripciones =
                suscripcionRepository.findByUsuarioIdAndActivaTrue(recordatorio.getUsuarioId());
        if (suscripciones.isEmpty()) {
            MotivoNotificacion motivo = suscripcionRepository.countByUsuarioId(recordatorio.getUsuarioId()) == 0
                    ? MotivoNotificacion.SIN_PERMISO
                    : MotivoNotificacion.SIN_SUSCRIPCION;
            bitacora.registrarOmision(recordatorio.getUsuarioId(), recordatorio.getId(), motivo, ahora);
            return;
        }

        for (PushSubscription suscripcion : suscripciones) {
            PushService.Resultado resultado = pushService.enviar(
                    suscripcion, habito.nombre(), recordatorio.getMensaje(), recordatorio.getHabitoId());
            if (resultado.enviado()) {
                bitacora.registrarEnvio(recordatorio.getUsuarioId(), recordatorio.getId(), ahora);
                return;
            }
        }

        bitacora.registrarOmision(recordatorio.getUsuarioId(), recordatorio.getId(),
                MotivoNotificacion.ERROR_PUSH, ahora);
    }

    private HabitoInfo obtenerHabito(Long habitoId) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT usuario_id, nombre, activo, eliminado_en FROM habitos WHERE id = ?",
                    (rs, fila) -> new HabitoInfo(rs.getLong("usuario_id"), rs.getString("nombre"),
                            rs.getBoolean("activo"), rs.getTimestamp("eliminado_en")),
                    habitoId);
        } catch (EmptyResultDataAccessException ex) {
            log.warn("No se encontró el hábito {} para el recordatorio.", habitoId);
            return null;
        }
    }

    private boolean contieneDia(String diasSemana, int dia) {
        for (String parte : diasSemana.split(",")) {
            try {
                if (Integer.parseInt(parte.trim()) == dia) {
                    return true;
                }
            } catch (NumberFormatException ex) {
                log.warn("Día de recordatorio inválido: {}", parte);
            }
        }
        return false;
    }

    private record HabitoInfo(Long usuarioId, String nombre, boolean activo, Timestamp eliminadoEn) {
    }
}
