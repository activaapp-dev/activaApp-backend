package com.activaapp.recordatorio.service;

import com.activaapp.common.api.BadRequestException;
import com.activaapp.common.api.NotFoundException;
import com.activaapp.recordatorio.dto.ActualizarEstadoHabitoRequest;
import com.activaapp.recordatorio.dto.ActualizarEstadoRecordatorioRequest;
import com.activaapp.recordatorio.dto.ActualizarPreferenciaNotificacionRequest;
import com.activaapp.recordatorio.dto.PreferenciaHabitoResponse;
import com.activaapp.recordatorio.dto.PreferenciaNotificacionResponse;
import com.activaapp.recordatorio.entity.PreferenciaHabitoNotificacion;
import com.activaapp.recordatorio.entity.PreferenciaNotificacion;
import com.activaapp.recordatorio.entity.Recordatorio;
import com.activaapp.recordatorio.repository.PreferenciaHabitoNotificacionRepository;
import com.activaapp.recordatorio.repository.PreferenciaNotificacionRepository;
import com.activaapp.recordatorio.repository.RecordatorioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PreferenciaNotificacionService {

    private final PreferenciaNotificacionRepository preferenciaRepository;
    private final PreferenciaHabitoNotificacionRepository preferenciaHabitoRepository;
    private final RecordatorioRepository recordatorioRepository;

    public PreferenciaNotificacionService(PreferenciaNotificacionRepository preferenciaRepository,
                                          PreferenciaHabitoNotificacionRepository preferenciaHabitoRepository,
                                          RecordatorioRepository recordatorioRepository) {
        this.preferenciaRepository = preferenciaRepository;
        this.preferenciaHabitoRepository = preferenciaHabitoRepository;
        this.recordatorioRepository = recordatorioRepository;
    }

    @Transactional(readOnly = true)
    public PreferenciaNotificacionResponse obtenerPreferencias(Long usuarioId) {
        PreferenciaNotificacion preferencia = preferenciaRepository.findByUsuarioId(usuarioId)
                .orElseGet(() -> crearPorDefecto(usuarioId));
        return new PreferenciaNotificacionResponse(preferencia.isNotificacionesActivas(),
                preferencia.getLimiteDiario());
    }

    @Transactional
    public PreferenciaNotificacionResponse actualizarPreferencias(Long usuarioId,
                                                                  ActualizarPreferenciaNotificacionRequest request) {
        PreferenciaNotificacion preferencia = preferenciaRepository.findByUsuarioId(usuarioId)
                .orElseGet(() -> crearPorDefecto(usuarioId));

        if (request.notificacionesActivas() != null) {
            preferencia.setNotificacionesActivas(request.notificacionesActivas());
        }
        if (request.limiteDiario() != null) {
            validarLimite(request.limiteDiario());
            preferencia.setLimiteDiario(request.limiteDiario());
        }

        preferencia = preferenciaRepository.save(preferencia);
        return new PreferenciaNotificacionResponse(preferencia.isNotificacionesActivas(),
                preferencia.getLimiteDiario());
    }

    @Transactional(readOnly = true)
    public PreferenciaHabitoResponse obtenerPreferenciaHabito(Long usuarioId, Long habitoId) {
        PreferenciaHabitoNotificacion preferencia = preferenciaHabitoRepository
                .findByHabitoIdAndUsuarioId(habitoId, usuarioId)
                .orElseGet(() -> crearHabitoPorDefecto(habitoId, usuarioId));
        return new PreferenciaHabitoResponse(preferencia.getHabitoId(), preferencia.isActiva());
    }

    @Transactional
    public PreferenciaHabitoResponse actualizarPreferenciaHabito(Long usuarioId, Long habitoId,
                                                                 ActualizarEstadoHabitoRequest request) {
        PreferenciaHabitoNotificacion preferencia = preferenciaHabitoRepository
                .findByHabitoIdAndUsuarioId(habitoId, usuarioId)
                .orElseGet(() -> crearHabitoPorDefecto(habitoId, usuarioId));

        preferencia.setActiva(request.activa());
        preferencia = preferenciaHabitoRepository.save(preferencia);
        return new PreferenciaHabitoResponse(preferencia.getHabitoId(), preferencia.isActiva());
    }

    @Transactional
    public void actualizarEstadoRecordatorio(Long usuarioId, Long recordatorioId,
                                             ActualizarEstadoRecordatorioRequest request) {
        Recordatorio recordatorio = recordatorioRepository.findByIdAndUsuarioId(recordatorioId, usuarioId)
                .orElseThrow(() -> new NotFoundException("Recordatorio no encontrado."));
        recordatorio.setActivo(request.activo());
        recordatorioRepository.save(recordatorio);
    }

    private PreferenciaNotificacion crearPorDefecto(Long usuarioId) {
        PreferenciaNotificacion preferencia = new PreferenciaNotificacion();
        preferencia.setUsuarioId(usuarioId);
        preferencia.setNotificacionesActivas(true);
        preferencia.setLimiteDiario(PreferenciaNotificacion.LIMITE_DIARIO_DEFAULT);
        return preferenciaRepository.save(preferencia);
    }

    private PreferenciaHabitoNotificacion crearHabitoPorDefecto(Long habitoId, Long usuarioId) {
        PreferenciaHabitoNotificacion preferencia = new PreferenciaHabitoNotificacion();
        preferencia.setHabitoId(habitoId);
        preferencia.setUsuarioId(usuarioId);
        preferencia.setActiva(true);
        return preferenciaHabitoRepository.save(preferencia);
    }

    private void validarLimite(int limite) {
        if (limite < PreferenciaNotificacion.LIMITE_DIARIO_MIN
                || limite > PreferenciaNotificacion.LIMITE_DIARIO_MAX) {
            throw new BadRequestException("LIMITE_INVALIDO",
                    "El límite debe estar entre 1 y 10.");
        }
    }
}
