package com.activaapp.recordatorio.service;

import com.activaapp.recordatorio.entity.EstadoNotificacion;
import com.activaapp.recordatorio.entity.MotivoNotificacion;
import com.activaapp.recordatorio.entity.NotificacionEnviada;
import com.activaapp.recordatorio.entity.TipoNotificacion;
import com.activaapp.recordatorio.repository.NotificacionEnviadaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class BitacoraNotificacionService {

    private final NotificacionEnviadaRepository repositorio;

    public BitacoraNotificacionService(NotificacionEnviadaRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Transactional
    public void registrarEnvio(Long usuarioId, Long recordatorioId, LocalDateTime fecha) {
        NotificacionEnviada registro = nuevaEntrada(usuarioId, recordatorioId, fecha);
        registro.setEstado(EstadoNotificacion.ENVIADA);
        registro.setDetalle("Push enviada.");
        repositorio.saveAndFlush(registro);
    }

    @Transactional
    public void registrarOmision(Long usuarioId, Long recordatorioId, MotivoNotificacion motivo,
                                 LocalDateTime fecha) {
        NotificacionEnviada registro = nuevaEntrada(usuarioId, recordatorioId, fecha);
        registro.setEstado(EstadoNotificacion.OMITIDA);
        registro.setMotivo(motivo);
        repositorio.saveAndFlush(registro);
    }

    private NotificacionEnviada nuevaEntrada(Long usuarioId, Long recordatorioId, LocalDateTime fecha) {
        NotificacionEnviada registro = new NotificacionEnviada();
        registro.setUsuarioId(usuarioId);
        registro.setRecordatorioId(recordatorioId);
        registro.setTipo(TipoNotificacion.RECORDATORIO);
        registro.setEnviadaEn(fecha);
        return registro;
    }
}
