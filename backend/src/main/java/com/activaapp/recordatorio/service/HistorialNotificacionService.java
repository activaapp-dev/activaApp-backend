package com.activaapp.recordatorio.service;

import com.activaapp.recordatorio.dto.NotificacionEnviadaResponse;
import com.activaapp.recordatorio.entity.NotificacionEnviada;
import com.activaapp.recordatorio.repository.NotificacionEnviadaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class HistorialNotificacionService {

    private static final int MESES_MAXIMOS = 6;

    private final NotificacionEnviadaRepository repositorio;
    private final Clock clock;

    public HistorialNotificacionService(NotificacionEnviadaRepository repositorio, Clock clock) {
        this.repositorio = repositorio;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<NotificacionEnviadaResponse> listar(Long usuarioId, LocalDateTime desde, LocalDateTime hasta) {
        LocalDateTime fin = hasta != null ? hasta : LocalDateTime.now(clock);
        LocalDateTime inicio = desde != null ? desde : fin.minusMonths(MESES_MAXIMOS);
        LocalDateTime limite = fin.minusMonths(MESES_MAXIMOS);
        if (inicio.isBefore(limite)) {
            inicio = limite;
        }
        if (inicio.isAfter(fin)) {
            return List.of();
        }
        return repositorio.findByUsuarioIdAndEnviadaEnBetweenOrderByEnviadaEnDesc(usuarioId, inicio, fin)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private NotificacionEnviadaResponse toResponse(NotificacionEnviada entrada) {
        return new NotificacionEnviadaResponse(entrada.getId(), entrada.getTipo(), entrada.getEstado(),
                entrada.getMotivo(), entrada.getEnviadaEn());
    }
}
