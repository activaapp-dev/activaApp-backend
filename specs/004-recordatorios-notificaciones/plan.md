# Implementation Plan: Recordatorios y Notificaciones

**Branch**: `004-recordatorios-notificaciones` | **Date**: 2026-11-11 | **Spec**: [spec.md](./spec.md)

**Input**: ERS v2.0 RF13–RF16; CU13–CU16; HU-11–HU-14. Contrato canónico en
`../000-producto/contracts/api.md`.

## Summary

Implementar recordatorios por hábito, preferencias globales/individuales, límite diario y
envío real de Web Push con VAPID. Un scheduler por minuto evalúa recordatorios en
America/Bogota y registra cada envío u omisión con su motivo. El frontend gestiona permisos
del navegador, formulario, toggles y límite.

## Technical Context

- **Backend**: Java 17, Spring Boot 3.3.5, JPA, Validation, Scheduler, Web Push (VAPID).
- **Frontend**: React 18, Service Worker, Push API, Notification API.
- **Storage**: MySQL `recordatorios`, `preferencias_notificacion`,
  `notificaciones_enviadas`, `push_subscriptions`.
- **Zona horaria**: America/Bogota; reinicio del conteo a las 00:00.

## Constitution Check

- [x] RF13–RF16 trazados a CU/HU y endpoints.
- [x] Envío real porque RF14 es Esencial.
- [x] Cada omisión registrada; sin PII ni claves push en logs.
- [x] Test-first para límite, permisos y toggles.

## Module Structure

```text
backend/src/main/java/com/activaapp/recordatorio/{controller,service,repository,entity,dto,push}
frontend/src/pages/recordatorios/
frontend/public/sw.js
```

## Design

### Backend

- `Recordatorio`: hábito, usuario, mensaje, hora, días ISO, activo.
- `PreferenciaNotificacion`: interruptor global y `limite_diario` 1–5 (default 5).
- `NotificacionEnviada`: estado `ENVIADA|OMITIDA|ERROR` y motivo.
- `PushSubscription`: endpoint, p256dh, auth, activa.
- `RecordatorioService`: CRUD, toggles, preferencias y `puedeEnviar()`.
- `PushService`: envía con VAPID; 404/410 desactiva suscripción.
- `NotificacionScheduler`: cada minuto; evalúa día/hora Bogotá; omite y registra.
- `RecordatorioController`: CRUD, preferencias, suscripciones e historial.

### Frontend

- Página Recordatorios: formulario (mensaje, hora, días), toggles global/por hábito, límite,
  estado de permiso y registro de suscripción.
- `sw.js`: recibe push y abre la app en el hábito correspondiente.

## Phases

1. Tests: validaciones, toggles, límite, omisiones y suscripciones.
2. Entidades, repositorios y migración V2.
3. Servicios de recordatorio y preferencias.
4. `PushService`, scheduler y bitácora.
5. Controlador y endpoints.
6. Página y service worker.
7. Integración con 002 (hábito eliminado) y 008 (alertas de racha).

## Testing

- Reloj fijo: 5 envíos, sexto omitido; reinicio a medianoche.
- Global off, hábito off, sin permiso, sin suscripción y push exitoso.
- Rotación de suscripciones y desactivación ante 404/410.
- Mensajes exactos y códigos de error.

## Risks

| Riesgo | Mitigación |
|--------|------------|
| A-3/A-4 límites contradictorios | Constante configurable 1–5 y aclaración registrada |
| Navegador cerrado | Web Push no garantiza entrega; registrar omisión |
| Claves push en logs | Excluir del logger y de la bitácora |
| Scheduler duplicado en varias instancias | Lock o `ShedLock` cuando haya más de una instancia |

## Out of Scope

Notificaciones por SMS/email, alertas de racha (008) y campañas masivas.
