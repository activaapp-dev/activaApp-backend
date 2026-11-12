# Research: Recordatorios y Notificaciones

## Decisiones

### D1. Web Push real en el MVP

**Decisión**: implementar VAPID, service worker, suscripciones y scheduler en este alcance.

**Razón**: RF14 es Esencial y CU14/HU-12 exigen el envío. El plan maestro anterior lo
difería; este plan lo corrige (A-2).

### D2. Límite diario 1–5

**Decisión**: rango 1–5, default 5, reinicio a las 00:00 Bogotá.

**Razón**: RF16 fija máximo 5 y CU16 define default 5. HU-14 propone 1–10; se registra la
contradicción A-4 y se aísla en una constante configurable.

### D3. Tope de enviadas, no de activas

**Decisión**: contar solo `ENVIADA` del día; las omitidas no consumen el límite.

**Razón**: RF16/HU-14/CU16 hablan de notificaciones enviadas. HU-11 CA4 habla de "activas";
queda pendiente A-3.

### D4. Bitácora con motivo

**Decisión**: cada evaluación registra `ENVIADA`, `OMITIDA` o `ERROR` con motivo
`LIMITE`, `SIN_PERMISO`, `GLOBAL_OFF`, `HABITO_OFF`, `SIN_SUSCRIPCION`, `ERROR_PUSH`.

**Razón**: CU14 FA01 exige registrar intentos; facilita diagnóstico y pruebas.

### D5. Permisos y suscripciones

**Decisión**: el frontend solicita permiso antes de guardar; el backend guarda varias
suscripciones por usuario y desactiva las que devuelvan 404/410.

**Razón**: CU13 FA01, HU-12 CA2, RNF14 (varios navegadores).

### D6. Activación/desactivación

**Decisión**: global y por hábito; global off prevalece; desactivar no elimina.

**Razón**: RF15, CU15 y HU-13.

## Conflictos

| ID | Conflicto | Tratamiento |
|----|-----------|-------------|
| A-3 | HU-11 CA4 "5 activas/día" vs RF16 "enviadas/día" | Se implementa enviadas; aclaración pendiente |
| A-4 | HU-14 1–10 vs ERS máximo 5 vs CU16 <1 | Se adopta 1–5 |
| A-2 | Plan maestro difería el push | Se implementa por RF14 |

## Riesgos

- Scheduler en múltiples instancias: usar lock distribuido antes de escalar.
- Zona horaria: calcular día/hora con `ZoneId.of("America/Bogota")`.
- Claves VAPID: obligatorias en producción; el arranque debe fallar si faltan.
