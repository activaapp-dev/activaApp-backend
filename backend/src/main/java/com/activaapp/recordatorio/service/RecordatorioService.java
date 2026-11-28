package com.activaapp.recordatorio.service;

import com.activaapp.common.api.NotFoundException;
import com.activaapp.recordatorio.dto.CrearRecordatorioRequest;
import com.activaapp.recordatorio.dto.RecordatorioResponse;
import com.activaapp.recordatorio.entity.Recordatorio;
import com.activaapp.recordatorio.repository.RecordatorioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RecordatorioService {

    private final RecordatorioRepository recordatorioRepository;

    public RecordatorioService(RecordatorioRepository recordatorioRepository) {
        this.recordatorioRepository = recordatorioRepository;
    }

    @Transactional
    public RecordatorioResponse crear(Long usuarioId, CrearRecordatorioRequest request) {
        Recordatorio recordatorio = new Recordatorio();
        recordatorio.setHabitoId(request.habitoId());
        recordatorio.setUsuarioId(usuarioId);
        recordatorio.setMensaje(request.mensaje());
        recordatorio.setHora(LocalTime.parse(request.hora()));
        recordatorio.setDiasSemana(request.diasSemana());
        if (request.activo() != null) {
            recordatorio.setActivo(request.activo());
        }

        recordatorio = recordatorioRepository.save(recordatorio);
        return toResponse(recordatorio);
    }

    @Transactional
    public RecordatorioResponse actualizar(Long usuarioId, Long recordatorioId,
                                           CrearRecordatorioRequest request) {
        Recordatorio recordatorio = recordatorioRepository.findByIdAndUsuarioId(recordatorioId, usuarioId)
                .orElseThrow(() -> new NotFoundException("Recordatorio no encontrado."));

        recordatorio.setMensaje(request.mensaje());
        recordatorio.setHora(LocalTime.parse(request.hora()));
        recordatorio.setDiasSemana(request.diasSemana());
        if (request.activo() != null) {
            recordatorio.setActivo(request.activo());
        }

        recordatorio = recordatorioRepository.save(recordatorio);
        return toResponse(recordatorio);
    }

    @Transactional
    public void eliminar(Long usuarioId, Long recordatorioId) {
        Recordatorio recordatorio = recordatorioRepository.findByIdAndUsuarioId(recordatorioId, usuarioId)
                .orElseThrow(() -> new NotFoundException("Recordatorio no encontrado."));
        recordatorioRepository.delete(recordatorio);
    }

    @Transactional(readOnly = true)
    public List<RecordatorioResponse> listarPorUsuario(Long usuarioId) {
        return recordatorioRepository.findByUsuarioId(usuarioId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<RecordatorioResponse> listarPorHabito(Long usuarioId, Long habitoId) {
        return recordatorioRepository.findByUsuarioIdAndHabitoId(usuarioId, habitoId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private RecordatorioResponse toResponse(Recordatorio recordatorio) {
        return new RecordatorioResponse(
                recordatorio.getId(),
                recordatorio.getHabitoId(),
                recordatorio.getMensaje(),
                recordatorio.getHora() != null ? recordatorio.getHora().toString() : null,
                recordatorio.getDiasSemana(),
                recordatorio.isActivo());
    }
}
