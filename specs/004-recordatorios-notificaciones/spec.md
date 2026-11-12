# Feature Specification: Recordatorios y Notificaciones

**Feature Branch**: `004-recordatorios-notificaciones` · **Status**: Draft

**Input**: ERS v2.0 §5.1 RF13–RF16 · CU13–CU16 · HU-11–HU-14 (Notion).

## User Scenarios & Testing

### US1 — Configurar recordatorio por hábito (RF13 / CU13 / HU-11)

1. **Given** un hábito activo, **When** defino mensaje, hora `HH:MM` y días, **Then** 201,
   "Recordatorio configurado correctamente." y queda programado para push.
2. **Given** un campo faltante u hora inválida, **When** guardo, **Then** 400 con el mensaje
   del campo y no se guarda.
3. **Given** el navegador sin permiso de notificaciones, **When** guardo, **Then** se solicita
   el permiso antes de continuar (CU13 FA01).
4. **Given** un recordatorio existente, **When** cambio hora o días, **Then** se actualiza sin
   duplicarse.
5. **Given** el servicio de notificaciones caído, **When** guardo, **Then** se informa el
   error y no se guarda.

### US2 — Activar/desactivar notificaciones (RF15 / CU15 / HU-13)

1. **Given** la configuración, **When** desactivo globalmente, **Then** no se envía ninguna
   notificación, aunque el hábito esté activo.
2. **Given** un hábito, **When** desactivo su interruptor, **Then** solo ese hábito deja de
   notificar; el recordatorio no se elimina.
3. **Given** un recordatorio desactivado, **When** lo reactivo, **Then** vuelve a enviar.
4. **Given** un cambio, **When** cierro y abro sesión, **Then** el estado persiste.

### US3 — Límite diario (RF16 / CU16 / HU-14)

1. **Given** el límite por defecto 5, **When** se han enviado 5 notificaciones hoy, **Then**
   la siguiente se omite y se registra el intento en logs.
2. **Given** un límite configurado en 3, **When** guardo, **Then** aplica de inmediato a los
   envíos posteriores.
3. **Given** un valor <1 o >5, **When** guardo, **Then** 400 y se conserva el valor anterior
   (A-4).
4. **Given** un nuevo día en America/Bogota, **When** son las 00:00, **Then** el conteo se
   reinicia.
5. **Given** que el estudiante desactivó todo, **When** llega la hora, **Then** no se envía y
   se registra `OMITIDA/GLOBAL_OFF`.

### US4 — Recibir notificación push web (RF14 / CU14 / HU-12)

1. **Given** recordatorio activo y permiso, **When** llega la hora y el día, **Then** se envía
   una push con el nombre del hábito.
2. **Given** el límite alcanzado, **When** llega la hora, **Then** se omite y se registra
   `OMITIDA/LIMITE`.
3. **Given** notificaciones bloqueadas en el navegador, **When** llega la hora, **Then** no se
   envía y se registra `OMITIDA/SIN_PERMISO`.
4. **Given** un hábito eliminado, **When** llega la hora, **Then** no se envía.

### Edge Cases

- Hora inválida o días vacíos → 400.
- Recordatorio de hábito de otro usuario → 404.
- Varias suscripciones por usuario (varios navegadores) → se conservan; 404/410 desactiva la
  suscripción.
- El envío real requiere navegador abierto y permiso (restricción del ERS).
- El límite cuenta solo notificaciones con estado `ENVIADA` del día Bogotá.
- Al eliminar un hábito, sus recordatorios se desactivan y no se envían.

## Requirements

- **FR-001**: CRUD de recordatorios por hábito con mensaje, hora y días ISO (RF13).
- **FR-002**: Envío Web Push con VAPID, service worker y scheduler por minuto (RF14).
- **FR-003**: Preferencia global y por hábito; el apagado global prevalece (RF15).
- **FR-004**: Límite diario configurable 1–5, default 5, reinicio a medianoche Bogotá (RF16).
- **FR-005**: Bitácora `notificaciones_enviadas` con estado y motivo; sin PII (RNF20).
- **FR-006**: Suscripciones Web Push por usuario; claves nunca en logs.
- **FR-007**: Omisiones registradas: `LIMITE`, `SIN_PERMISO`, `GLOBAL_OFF`, `HABITO_OFF`,
  `SIN_SUSCRIPCION`, `ERROR_PUSH`.

### Key Entities

- **Recordatorio**: hábito, usuario, mensaje, hora, días, activo.
- **PreferenciaNotificacion**: usuario, notificaciones_activas, limite_diario.
- **NotificacionEnviada**: usuario, recordatorio, tipo, estado, motivo, enviada_en.
- **PushSubscription**: usuario, endpoint, p256dh, auth, activa.

## Success Criteria

- **SC-001**: El límite diario nunca se excede en pruebas con reloj fijo.
- **SC-002**: Cada omisión tiene un motivo registrado y visible en el historial.
- **SC-003**: Cambiar preferencias afecta el siguiente envío, sin reiniciar sesión.
- **SC-004**: Las claves push y tokens no aparecen en logs.

## Assumptions & Conflicts

- A-3: HU-11 CA4 habla de "5 notificaciones activas/día"; RF16/HU-14/CU16 hablan de
  "enviadas/día". Se implementa el tope de enviadas; el de activas queda pendiente.
- A-4: HU-14 permite 1–10; ERS RF16 fija máximo 5; CU16 solo invalida <1. Se adopta 1–5 y
  se registra la aclaración.
- A-10: no hay límite documentado de recordatorios por hábito; se permiten varios y la UI
  ofrece uno por hábito.
- El envío real se implementa en este alcance porque RF14 es Esencial.

## Traceability

| RF | CU | HU | Endpoint / proceso |
|----|----|----|--------------------|
| RF13 | CU13 | HU-11 | POST/PUT/DELETE /recordatorios |
| RF14 | CU14 | HU-12 | Scheduler + POST /recordatorios/suscripciones |
| RF15 | CU15 | HU-13 | PATCH /recordatorios/{id}/estado, PUT /preferencias |
| RF16 | CU16 | HU-14 | GET/PUT /recordatorios/preferencias |
