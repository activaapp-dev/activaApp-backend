# Implementation Plan: Recordatorios y Notificaciones

**Branch**: `004-recordatorios-notificaciones` | **Date**: 2026-11-11 | **Spec**: [spec.md](./spec.md)

**Input**: ERS v2.0 RF13–RF16; CU13–CU16; HU-11–HU-14. Contrato canónico en
`../000-producto/contracts/api.md`.

## Summary

Implementar recordatorios por hábito, preferencias en dos niveles (global, hábito y
recordatorio), límite diario 1–10 y envío real de Web Push con VAPID. Un scheduler por minuto
evalúa recordatorios en America/Bogota con orden determinista y registra cada envío u omisión
con su motivo. El frontend gestiona permisos del navegador, formulario, toggles y límite.

## Technical Context

- **Backend**: Java 17, Spring Boot 3.3.5, JPA, Validation, Scheduler, Web Push (VAPID).
- **Frontend**: React 18, Service Worker, Push API, Notification API.
- **Storage**: MySQL `recordatorios`, `preferencias_notificacion`,
  `preferencias_habito_notificacion` (V5), `notificaciones_enviadas`,
  `push_subscriptions`.
- **Zona horaria**: America/Bogota fija, sin DST; reinicio del conteo a las 00:00.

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
- `PreferenciaNotificacion`: interruptor global y `limite_diario` 1–10 (default 5).
- `PreferenciaHabitoNotificacion`: interruptor por hábito (V5).
- `NotificacionEnviada`: estado `ENVIADA|OMITIDA|ERROR` y motivo.
- `PushSubscription`: endpoint, p256dh, auth, activa.
- `RecordatorioService`: CRUD, toggles en dos niveles, preferencias y `puedeEnviar()`.
- `PushService`: envía con VAPID; 404/410 desactiva suscripción.
- `NotificacionScheduler`: cada minuto; evalúa día/hora Bogotá, ordena por hora/ID y registra
  omisiones sin reprogramarlas.
- `RecordatorioController`: CRUD, preferencias, toggles por hábito/recordatorio e historial.
- `SuscripcionController`: `POST /recordatorios/push-subscription`.

### Frontend

- Página Recordatorios: formulario (mensaje, hora, días), toggles global/hábito/recordatorio,
  límite, estado de permiso y registro de suscripción con `VITE_VAPID_PUBLIC_KEY`.
- `sw.js`: recibe push y abre la app en el hábito correspondiente.

## Phases

1. Tests: validaciones, toggles en dos niveles, límite 1–10, omisiones y suscripciones.
2. Entidades, repositorios y migración V5 (`preferencias_habito_notificacion`).
3. Servicios de recordatorio y preferencias.
4. `PushService`, scheduler y bitácora.
5. Controlador y endpoints.
6. Página y service worker.
7. Integración con 002 (hábito eliminado).

## Testing

- Reloj fijo: 5 envíos, sexto omitido; reinicio a medianoche; rango aceptado 1–10.
- Orden por hora/ID y omisiones no reprogramadas.
- Global off, hábito off, recordatorio off, sin permiso, sin suscripción y push exitoso.
- Rotación de suscripciones y desactivación ante 404/410.
- Mensajes exactos y códigos de error.

## Risks

| Riesgo | Mitigación |
|--------|------------|
| Límite interpretado como tope de activos | Documentado: solo se limita el envío; el sexto se guarda |
| Navegador cerrado | Web Push no garantiza entrega; registrar omisión |
| Claves push en logs | Excluir del logger y de la bitácora |
| Scheduler duplicado en varias instancias | Lock o `ShedLock` cuando haya más de una instancia |
| Estado de hábito y recordatorio divergentes | Tabla V5 separada; apagar hábito no sobrescribe recordatorios |

## Decisiones cerradas con QA/PO

La matriz completa está en `spec.md`. No quedan pendientes:

- **A-3**: sin tope de activos; se limita el envío.
- **A-7**: rango 1–10, default 5.
- **A-9**: `America/Bogota` fija, 00:00, sin DST.
- **A-10**: hora ascendente y desempate por ID.
- **A-12**: dos niveles independientes; envío efectivo AND.
- **A-5/A-15**: catálogo mínimo; sin confirmaciones para toggles ni límite.
- **Eliminación**: soft delete del hábito; recordatorios inactivos; historial conservado.

## Out of Scope

Notificaciones por SMS/email, alertas de racha (008) y campañas masivas.
