package com.activaapp.recordatorio.dto;

import com.activaapp.recordatorio.entity.EstadoNotificacion;
import com.activaapp.recordatorio.entity.MotivoNotificacion;
import com.activaapp.recordatorio.entity.TipoNotificacion;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

public record NotificacionEnviadaResponse(
        Long id,
        TipoNotificacion tipo,
        EstadoNotificacion estado,
        MotivoNotificacion motivo,
        @JsonProperty("enviada_en") LocalDateTime enviadaEn
) {
}
