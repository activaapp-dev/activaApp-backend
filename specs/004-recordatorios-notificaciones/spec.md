# Feature Specification: Recordatorios y Notificaciones

**Feature Branch**: `004-recordatorios-notificaciones` · **Status**: Draft

**Input**: ERS v2.0 §5.1 RF13–RF16 · CU13–CU16 · HU-11–HU-14 (Notion).

**Fuente normativa**: Notion (ERS v2.0, CU13–CU16, HU-11–HU-14 y CP11–CP14) es la
referencia de producto y QA. Esta spec deriva las decisiones de implementación; toda
desviación se registra en [Decisiones, aclaraciones y conflictos](#decisiones-aclaraciones-y-conflictos)
y requiere ratificación del PO/QA antes de considerarse cerrada.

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
6. **Given** más de 5 recordatorios activos, **When** guardo otro, **Then** se guarda y el
   scheduler limita los envíos al cupo diario (A-3).

### US2 — Activar/desactivar notificaciones (RF15 / CU15 / HU-13)

1. **Given** la configuración, **When** desactivo globalmente, **Then** no se envía ninguna
   notificación, aunque el hábito y el recordatorio estén activos.
2. **Given** un hábito, **When** desactivo su interruptor, **Then** solo ese hábito deja de
   notificar; sus recordatorios no se eliminan y conservan su estado individual.
3. **Given** un recordatorio desactivado, **When** lo reactivo, **Then** vuelve a enviar si el
   hábito y el interruptor global están activos.
4. **Given** un cambio, **When** cierro y abro sesión, **Then** el estado persiste.
5. **Given** un recordatorio individual apagado, **When** apago y reactivo el hábito, **Then**
   el recordatorio individual sigue apagado (A-13).

### US3 — Límite diario (RF16 / CU16 / HU-14)

1. **Given** el límite por defecto 5, **When** se han enviado 5 notificaciones hoy, **Then**
   la siguiente se omite y se registra el intento en logs.
2. **Given** un límite configurado en 3, **When** guardo, **Then** aplica de inmediato a los
   envíos posteriores.
3. **Given** un valor <1 o >10, **When** guardo, **Then** 400 con "El límite debe estar
   entre 1 y 10." y se conserva el valor anterior (A-7).
4. **Given** un nuevo día en America/Bogota, **When** son las 00:00, **Then** el conteo se
   reinicia.
5. **Given** que el estudiante desactivó todo, **When** llega la hora, **Then** no se envía y
   se registra `OMITIDA/GLOBAL_OFF`.

### US4 — Recibir notificación push web (RF14 / CU14 / HU-12)

1. **Given** recordatorio activo y permiso, **When** llega la hora y el día, **Then** se envía
   una push con el mensaje configurado y el nombre del hábito.
2. **Given** el límite alcanzado, **When** llega la hora, **Then** se omite y se registra
   `OMITIDA/LIMITE`.
3. **Given** notificaciones bloqueadas en el navegador, **When** llega la hora, **Then** no se
   envía y se registra `OMITIDA/SIN_PERMISO`.
4. **Given** un hábito eliminado, **When** llega la hora, **Then** no se envía.

### Edge Cases

- Hora inválida o días vacíos → 400 con el mensaje del campo.
- Frecuencia diaria = días ISO `1,2,3,4,5,6,7`; días específicos = subconjunto no vacío.
- Recordatorio de hábito de otro usuario → 404.
- Varias suscripciones por usuario (varios navegadores) → se conservan; 404/410 desactiva la
  suscripción.
- El envío real requiere navegador abierto y permiso (restricción del ERS).
- El límite cuenta solo notificaciones con estado `ENVIADA` del día Bogotá.
- Se permiten más de 5 recordatorios activos; el scheduler envía hasta el cupo y registra las
  omisiones (A-3).
- Con más recordatorios que cupo, se atienden por hora ascendente y, en empate, por ID
  ascendente; los omitidos se registran y no se reprograman (A-10).
- Al eliminar un hábito, sus recordatorios se desactivan y no se envían; se conserva el
  historial (CP11.13/CP6.3).

## Requirements

- **FR-001**: CRUD de recordatorios por hábito con mensaje, hora, días ISO 1–7 y activo;
  la frecuencia diaria se representa con `1,2,3,4,5,6,7` (RF13). Se permiten varios
  recordatorios por hábito.
- **FR-002**: Envío Web Push con VAPID, service worker y scheduler por minuto; el payload
  incluye el mensaje configurado y el nombre del hábito (RF14).
- **FR-003**: Preferencias en dos niveles: global y hábito, más el estado individual del
  recordatorio. El envío efectivo requiere global activo **y** hábito activo **y**
  recordatorio activo; el apagado global prevalece sin sobrescribir los otros estados
  (RF15, A-12).
- **FR-004**: Límite diario configurable **1–10**, default **5**, aplicación inmediata y
  reinicio a las 00:00 de `America/Bogota` (RF16, A-7, A-9). RF16 del ERS menciona máximo 5;
  se interpreta como valor por defecto, no como tope rígido.
- **FR-005**: Bitácora `notificaciones_enviadas` con estado y motivo; sin PII (RNF9, RNF20).
- **FR-006**: Suscripciones Web Push por usuario; claves nunca en logs.
- **FR-007**: Omisiones registradas: `LIMITE`, `SIN_PERMISO`, `GLOBAL_OFF`, `HABITO_OFF`,
  `SIN_SUSCRIPCION`, `ERROR_PUSH`.
- **FR-008**: Orden de atención determinista por `hora` ascendente y, en empate, por ID de
  recordatorio ascendente; una omisión no se reprograma para el mismo día (A-10).
- **FR-009**: Catálogo mínimo de mensajes: solo se definen los textos de la tabla siguiente;
  los toggles y el guardado del límite no muestran confirmación (A-5/A-15).

### Catálogo de mensajes

| Caso | Mensaje exacto |
|------|----------------|
| Recordatorio creado | `Recordatorio configurado correctamente.` |
| Campo obligatorio faltante | `Este campo es obligatorio.` |
| Hora inválida | `Ingresa una hora válida en formato HH:MM.` |
| Días vacíos | `Selecciona al menos un día.` |
| Mensaje demasiado largo | `El mensaje no puede superar los 140 caracteres.` |
| Límite fuera de rango | `El límite debe estar entre 1 y 10.` |

Las respuestas 401/403/404 usan el mensaje genérico existente de la API; no se inventan textos
nuevos para toggles, actualización, eliminación ni guardado del límite.

### Key Entities

- **Recordatorio**: hábito, usuario, mensaje, hora, días, activo.
- **PreferenciaNotificacion**: usuario, notificaciones_activas, limite_diario.
- **PreferenciaHabitoNotificacion**: usuario, hábito, activa, updated_at (V3 planificado).
- **NotificacionEnviada**: usuario, recordatorio, tipo, estado, motivo, enviada_en.
- **PushSubscription**: usuario, endpoint, p256dh, auth, activa.

## Success Criteria

- **SC-001**: El límite diario nunca se excede en pruebas con reloj fijo.
- **SC-002**: Cada omisión tiene un motivo registrado y visible en el historial.
- **SC-003**: Cambiar preferencias afecta el siguiente envío, sin reiniciar sesión.
- **SC-004**: Las claves push y tokens no aparecen en logs.

## Decisiones, aclaraciones y conflictos

### Matriz Notion → spec

Los identificadores `A-n` son los de Notion (CP11, CP12 y CP13). No deben reutilizarse para
decisiones propias de la spec.

| ID | Tema en Notion | Decisión en esta spec | Alineación |
|----|----------------|------------------------|------------|
| A-1 | Nivel de desactivación | Dos niveles independientes: hábito (`preferencias_habito_notificacion.activa`) y recordatorio (`recordatorios.activo`) | Resuelta con A-12 |
| A-2 | Frecuencia diaria o días específicos | `dias_semana` ISO; diaria = `1,2,3,4,5,6,7` | Resuelta en modelo y contrato |
| A-3 | Tope de 5 activas/día vs enviadas/día | Solo se limita el envío diario; no hay tope de recordatorios activos | Resuelta: CP11.8/CP11.9 permiten guardar el sexto; se omite al enviar |
| A-4 | Mecanismo de inspección autorizado de QA | Fuera del alcance de esta spec; lo define QA | QA |
| A-5 | Catálogo de mensajes del módulo | Catálogo mínimo con textos exactos para creación y validaciones | Resuelta |
| A-6 | Vigencia del cambio de límite | Aplicación inmediata al siguiente envío | Resuelta según HU-14 CA3/CU16; corregir la premisa de CP12 A-6 |
| A-7 | Tope máximo del límite | **1–10**, default 5 | Resuelta: RF16 “máximo 5” se interpreta como default; prevalece HU-14/CP14 |
| A-8 | Contador: activas o enviadas; omitidas/error | Solo `ENVIADA`; omitidas y errores no consumen cuota | Resuelta |
| A-9 | Corte del día, zona horaria y DST | 00:00 `America/Bogota`, sin DST | Resuelta: CP12.15 se documenta como zona efectiva fija |
| A-10 | Prioridad con más recordatorios que cupo | Hora ascendente y desempate por ID ascendente; omitidos no se reprograman | Resuelta |
| A-11 | Estado inicial de interruptores | Global activo; hábito activo; recordatorio activo al crear | Resuelta |
| A-12 | Interruptor por hábito vs por recordatorio | Dos niveles: hábito + recordatorio; envío efectivo = global AND hábito AND recordatorio | Resuelta |
| A-13 | Efecto del apagado global sobre el estado individual | Conserva los estados de hábito y recordatorio; reactivar restaura el envío efectivo | Resuelta |
| A-14 | Guardado explícito vs aplicación inmediata | Inmediato; afecta el siguiente envío sin reiniciar sesión | Resuelta |
| A-15 | Mensaje o confirmación al guardar configuración | Sin confirmación para toggles ni límite; el estado visible es la confirmación | Resuelta |

### Decisiones propias

| ID | Decisión | Razón |
|----|----------|-------|
| D1 | Web Push real con VAPID, service worker y scheduler en este alcance | RF14 es Esencial y CU14/HU-12 exigen envío |
| D2 | Límite 1–10, default 5 | HU-14 y CP14 fijan 1–10; RF16 “máximo 5” se interpreta como default |
| D3 | Contar solo `ENVIADA` | RF16/HU-14/CU16 hablan de enviadas |
| D4 | Bitácora con estado y motivo; sin PII | CU14 FA01, RNF9 y RNF20 |
| D5 | Varias suscripciones por usuario; 404/410 desactiva | CU13 FA01 y HU-12 CA2 |
| D6 | Dos niveles: hábito y recordatorio | HU-13 y CP13.4/CP13.15; CP11.8 usa varios recordatorios por hábito |
| D7 | Día y hora fijos en `America/Bogota`, sin DST | Coherencia con el resto del producto; Colombia no aplica DST |
| D8 | Historial de notificaciones máximo 6 meses | Decisión propia; no exigida por Notion |
| D9 | Scheduler cada minuto | Precisión `HH:MM` de RF13/RF14 |
| D10 | Modelo y UI permiten varios recordatorios por hábito | CP11.8 configura cuatro para el mismo hábito; el toggle del hábito controla todos |
| D11 | Catálogo mínimo de mensajes, sin confirmaciones para toggles | HU-11 solo exige el éxito de creación; evita inventar textos |

### Resoluciones de conflictos

Decisiones ratificadas por PO/QA el 2026-11-16. No quedan conflictos abiertos. Las
desviaciones frente a Notion se cierran así:

1. **A-7 / rango del límite**: se adopta **1–10**, default **5**. HU-14, CP14.2, CP14.4 y
   CP12.16 son la referencia; RF16 “máximo 5” se interpreta como valor por defecto.
2. **A-3 / tope de activas**: no hay tope de recordatorios activos. Se pueden guardar más de
   5; el scheduler limita los envíos y registra `OMITIDA/LIMITE`. CP11.9 deja de estar
   bloqueado: el sexto se guarda y se omite al enviar.
3. **A-10 / prioridad**: orden por `hora` ascendente y desempate por ID ascendente. Los
   omitidos se registran y no se reprograman para el mismo día.
4. **Eliminación de hábito**: HU-11 CA6, CP11.13 y CP6.3 usan "desactivar".
   Se adopta soft delete del hábito y `recordatorios.activo=false`; se conserva el historial.
5. **A-9 / zona horaria**: CP12.15 pide no asumir una zona concreta; se fija
   `America/Bogota` como zona efectiva del producto, corte 00:00 y sin DST.
6. **A-12 / niveles de desactivación**: dos niveles independientes, hábito y recordatorio. El
   envío efectivo requiere global AND hábito AND recordatorio. Apagar el hábito no borra ni
   sobrescribe el estado individual.
7. **A-5/A-15 / mensajes**: catálogo mínimo. Solo el éxito de creación y las validaciones
   tienen texto; toggles y límite no muestran confirmación.

## Traceability

| RF | CU | HU | Endpoint / proceso |
|----|----|----|--------------------|
| RF13 | CU13 | HU-11 | POST/PUT/DELETE /recordatorios |
| RF14 | CU14 | HU-12 | Scheduler + POST /recordatorios/suscripciones |
| RF15 | CU15 | HU-13 | PATCH /recordatorios/{id}/estado, PATCH /recordatorios/habitos/{habito_id}/estado, PUT /preferencias |
| RF16 | CU16 | HU-14 | GET/PUT /recordatorios/preferencias |
