# Feature Specification: Racha de Hábitos (Fase 1)

**Feature Branch**: `008-racha-habitos` · **Status**: Draft

**Input**: ERS §4.9 y RF33–RF36 · Casos de uso Subsistema 9.

## User Scenarios & Testing

### US1 — Contador y récord (P1)

1. **Given** cumplimientos en días consecutivos, **When** abro mi racha, **Then** veo los
   días consecutivos actuales y mi récord histórico.
2. **Given** un día sin ningún cumplimiento, **When** consulto, **Then** la racha se rompe
   (salvo protección) y el récord se conserva.

### US2 — Alerta de racha en riesgo (P1)

1. **Given** hábitos pendientes al final del día, **When** el sistema evalúa la racha,
   **Then** marca `en_riesgo=true` y encola una notificación RACHA_RIESGO (respetando el
   límite diario).

### US3 — Mensaje al perder la racha (P1)

1. **Given** una racha rota, **When** abro la app, **Then** veo un mensaje empático y
   motivador para empezar de nuevo.

### US4 — Protección en alta carga (P1)

1. **Given** un período de alta carga activo, **When** no registro hábitos, **Then** la
   racha no se rompe durante esos días.
2. **Given** protección vigente, **When** registro hábitos, **Then** la racha se mantiene y
   continúa al terminar el período.

### Edge Cases

- Primer día de uso → racha 1 si cumple, 0 si no.
- Dos registros el mismo día → cuentan como un día.
- Períodos protegidos consecutivos → se saltan sin incrementar.
- Zona horaria: el corte del día es 00:00 America/Bogota.
- Sin hábitos activos → racha 0 y mensaje de inicio.

## Requirements

- **FR-001**: Calcular días consecutivos con al menos un cumplimiento.
- **FR-002**: Mantener récord histórico aunque la racha se rompa.
- **FR-003**: Marcar `en_riesgo` si hay hábitos pendientes al final del día.
- **FR-004**: Encolar alerta de riesgo respetando preferencias y límite diario.
- **FR-005**: Mensaje empático al romperse la racha.
- **FR-006**: Proteger la racha derivando `protegida_hasta` de los períodos de alta carga
  académica (RF36).

### Key Entities

- **Racha**: usuario, dias_consecutivos, record_historico, ultima_fecha_cumplimiento,
  protegida_hasta.

## Success Criteria

- **SC-001**: El cálculo coincide con casos manuales en tests (incluye protección).
- **SC-002**: La consulta de racha responde <3 s.
- **SC-003**: La alerta de riesgo nunca excede el límite diario de notificaciones.

## Assumptions

- La protección se deriva de los períodos `EVALUACION`/`ENTREGA` de 007; `protegida_hasta`
  corresponde al fin del período vigente.
- `POST /racha/proteger` solo acepta un `hasta` dentro del período de alta carga vigente; no
  permite fechas arbitrarias.
- La alerta de riesgo usa el envío push real del módulo 004 y su límite diario.
