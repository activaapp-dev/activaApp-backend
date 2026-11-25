# Feature Specification: Contexto Académico

**Feature Branch**: `007-contexto-academico` · **Status**: Draft

**Input**: ERS §4.8 y RF29–RF32 · Casos de uso Subsistema 8.

## User Scenarios & Testing

### US1 — Gestionar mi calendario académico (P1)

1. **Given** sesión activa, **When** agrego un período con título, tipo y fechas, **Then**
   queda en mi calendario personal.
2. **Given** un período, **When** lo modifico o elimino, **Then** el modo académico se
   recalcula de inmediato.

### US2 — Activación automática de modos (P1)

1. **Given** hoy dentro de un período de evaluación/entrega, **When** abro el panel, **Then**
   el modo es ALERTA.
2. **Given** un período próximo (≤3 días), **When** consulto, **Then** el modo es
   RECUPERACION.
3. **Given** sin períodos activos ni próximos, **When** consulto, **Then** el modo es NORMAL.

### US3 — Mensajes y exigencia adaptativa (P1)

1. **Given** modo ALERTA, **When** veo el panel, **Then** el mensaje es empático y la
   exigencia mínima de hábitos se reduce.

### US4 — Ver modo activo y próximo cambio (P1)

1. **Given** un período vigente, **When** abro el panel, **Then** veo el modo, su rango y la
   fecha del próximo cambio.

### Edge Cases

- Período con `fecha_fin` anterior a `fecha_inicio` → 400.
- Períodos solapados → se permite; prevalece el que contiene hoy (ALERTA).
- Cambio de día en America/Bogota → recálculo automático en la siguiente consulta.
- Sin calendario → NORMAL.

## Requirements

- **FR-001**: CRUD de períodos académicos por estudiante.
- **FR-002**: Tipos EVALUACION, ENTREGA, OTRO.
- **FR-003**: Cálculo derivado del modo (no persistido) en America/Bogota.
- **FR-004**: Mensaje adaptativo y `habitos_minimos` por modo.
- **FR-005**: Exponer modo activo, rango y próximo cambio.
- **FR-006**: RF36 usa estos períodos para proteger la racha.

### Key Entities

- **PeriodoAcademico**: usuario, titulo, tipo, fecha_inicio, fecha_fin.
- **ModoAcademico** (derivado): NORMAL, ALERTA, RECUPERACION.

## Success Criteria

- **SC-001**: Editar fechas cambia el modo en la siguiente consulta (<3 s).
- **SC-002**: El 100% de los cálculos usa America/Bogota.
- **SC-003**: Los tests cubren los tres modos y el próximo cambio.

## Assumptions

- "Alta carga" = período de tipo EVALUACION o ENTREGA.
- La reducción de exigencia se refleja en `habitos_minimos` y en el mensaje.
