package com.activaapp.recordatorio.dto;

import jakarta.validation.constraints.NotBlank;

public record PushSubscriptionRequest(
        @NotBlank(message = "Este campo es obligatorio.")
        String endpoint,

        @NotBlank(message = "Este campo es obligatorio.")
        String p256dh,

        @NotBlank(message = "Este campo es obligatorio.")
        String auth
) {
}
