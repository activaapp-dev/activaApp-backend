package com.activaapp.recordatorio.controller;

import com.activaapp.common.security.UsuarioPrincipal;
import com.activaapp.recordatorio.dto.PushSubscriptionRequest;
import com.activaapp.recordatorio.dto.PushSubscriptionResponse;
import com.activaapp.recordatorio.service.SuscripcionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/recordatorios")
public class SuscripcionController {

    private final SuscripcionService suscripcionService;

    public SuscripcionController(SuscripcionService suscripcionService) {
        this.suscripcionService = suscripcionService;
    }

    @PostMapping("/push-subscription")
    public ResponseEntity<PushSubscriptionResponse> crear(
            @AuthenticationPrincipal UsuarioPrincipal principal,
            @Valid @RequestBody PushSubscriptionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(suscripcionService.crear(principal.getId(), request));
    }
}
