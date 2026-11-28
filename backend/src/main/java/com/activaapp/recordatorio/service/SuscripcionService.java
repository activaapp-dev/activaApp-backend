package com.activaapp.recordatorio.service;

import com.activaapp.common.api.BadRequestException;
import com.activaapp.recordatorio.dto.PushSubscriptionRequest;
import com.activaapp.recordatorio.dto.PushSubscriptionResponse;
import com.activaapp.recordatorio.entity.PushSubscription;
import com.activaapp.recordatorio.repository.PushSubscriptionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SuscripcionService {

    private final PushSubscriptionRepository repositorio;

    public SuscripcionService(PushSubscriptionRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Transactional
    public PushSubscriptionResponse crear(Long usuarioId, PushSubscriptionRequest request) {
        return repositorio.findByEndpoint(request.endpoint())
                .map(existente -> {
                    if (!existente.getUsuarioId().equals(usuarioId)) {
                        throw new BadRequestException("SOLICITUD_INVALIDA", "La solicitud no es válida.");
                    }
                    return new PushSubscriptionResponse(existente.getId());
                })
                .orElseGet(() -> {
                    PushSubscription suscripcion = new PushSubscription();
                    suscripcion.setUsuarioId(usuarioId);
                    suscripcion.setEndpoint(request.endpoint());
                    suscripcion.setP256dh(request.p256dh());
                    suscripcion.setAuth(request.auth());
                    suscripcion.setActiva(true);
                    return new PushSubscriptionResponse(repositorio.saveAndFlush(suscripcion).getId());
                });
    }
}
