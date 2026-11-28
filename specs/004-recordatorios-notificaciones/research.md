# Research: Recordatorios y Notificaciones

## Decisiones

### D1. Web Push real en el MVP

**Decisión**: implementar VAPID, service worker, suscripciones y scheduler en este alcance.

**Razón**: RF14 es Esencial y CU14/HU-12 exigen el envío. El plan maestro anterior lo
difería; este plan lo corrige (R-3).

### D2. Límite diario 1–10

**Decisión**: rango **1–10**, default **5**, reinicio a las 00:00 Bogotá.

**Razón**: HU-14, CP14.2, CP14.4 y CP12.16 fijan 1–10. RF16 menciona “máximo 5”; se
interpreta como valor por defecto, no como tope rígido (A-7 resuelta).

### D3. Tope de enviadas, no de activas

**Decisión**: contar solo `ENVIADA` del día; no hay tope de recordatorios activos y las
omitidas no consumen el límite.

**Razón**: RF16/HU-14/CU16 hablan de notificaciones enviadas. CP11.8/CP11.9 permiten guardar
más de 5; el sexto se guarda y se omite al enviar (A-3 resuelta).

### D4. Bitácora con motivo

**Decisión**: cada evaluación registra `ENVIADA`, `OMITIDA` o `ERROR` con motivo
`LIMITE`, `SIN_PERMISO`, `GLOBAL_OFF`, `HABITO_OFF`, `SIN_SUSCRIPCION`, `ERROR_PUSH`.

**Razón**: CU14 FA01 exige registrar intentos; facilita diagnóstico y pruebas.

### D5. Permisos y suscripciones

**Decisión**: el frontend solicita permiso antes de guardar; el backend guarda varias
suscripciones por usuario y desactiva las que devuelvan 404/410.

**Razón**: CU13 FA01 y HU-12 CA2 (suscripciones en varios navegadores).

### D6. Activación/desactivación en dos niveles

**Decisión**: estados independientes global, hábito y recordatorio. Envío efectivo = los tres
activos. Global off prevalece y no sobrescribe los otros estados; apagar el hábito no borra ni
modifica el estado individual.

**Razón**: RF15, CU15, HU-13, CP13.4/CP13.15 y CP11.8 (varios recordatorios por hábito). A-1 y
A-12 resueltas. Se requiere `preferencias_habito_notificacion` en V5.

### D7. Orden determinista de envío

**Decisión**: atender por `hora` ascendente y desempatar por ID de recordatorio ascendente.
Los omitidos se registran y no se reprograman para el mismo día.

**Razón**: A-10 resuelta; evita comportamiento no determinista cuando hay más recordatorios
que cupo.

### D8. Catálogo mínimo de mensajes

**Decisión**: definir solo el éxito de creación y los mensajes de validación; toggles y
guardado del límite no muestran confirmación.

**Razón**: A-5/A-15 resueltas; evita inventar textos no respaldados por Notion.

## Conflictos

Los `A-n` son de Notion. Los `R-n` son conflictos propios de esta spec; no reutilizan la
numeración de Notion.

| ID | Conflicto | Tratamiento |
|----|-----------|-------------|
| R-1 | A-3: HU-11 CA4 "5 activas/día" vs RF16 "enviadas/día" | Resuelto: solo se limita el envío; sin tope de activos |
| R-2 | A-7: HU-14/CP14 1–10 vs ERS máximo 5 vs CU16 <1 | Resuelto: rango 1–10, default 5; RF16 se interpreta como default |
| R-3 | Plan maestro difería el push | Se implementa por RF14 |
| R-4 | A-6: CU16 vs CP12 sobre vigencia inmediata del límite | Se aplica de inmediato |
| R-5 | A-9: corte del día, zona horaria y DST | Resuelto: `America/Bogota` fija, 00:00, sin DST |
| R-6 | A-10: prioridad con más recordatorios que cupo | Resuelto: hora ascendente y ID ascendente |
| R-7 | A-12: hábito vs recordatorio | Resuelto: dos niveles independientes; envío efectivo AND |
| R-8 | Eliminación de hábito: HU-11 CA6 vs CP11.13/CP6.3 | Resuelto: soft delete y recordatorios inactivos; historial conservado |
| R-9 | A-5/A-15: catálogo de mensajes | Resuelto: catálogo mínimo, sin confirmaciones para toggles |

## Riesgos

- Scheduler en múltiples instancias: usar lock distribuido antes de escalar.
- Zona horaria: calcular día/hora con `ZoneId.of("America/Bogota")`.
- Claves VAPID: obligatorias en producción; el arranque debe fallar si faltan.
