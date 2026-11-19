# Implementation Plan: Contexto Académico

**Branch**: `007-contexto-academico` | **Date**: 2026-11-11 | **Spec**: [spec.md](./spec.md)

**Input**: ERS v2.0 RF29–RF32. Contrato canónico en `../000-producto/contracts/api.md`.

## Summary

Implementar el CRUD de períodos académicos del estudiante y el cálculo del modo académico
derivado (Normal, Alerta, Recuperación). El modo no se persiste: se calcula con las fechas y
la zona America/Bogota, y se expone en el panel con un mensaje contextual.

## Technical Context

- **Backend**: Java 17, Spring Boot 3.3.5, JPA, Validation.
- **Frontend**: React 18, formulario de períodos y banner de modo.
- **Storage**: MySQL `periodos_academicos`.
- **Zona horaria**: America/Bogota; fechas sin hora.

## Constitution Check

- [x] RF29–RF32 trazados a la spec y endpoints.
- [x] Modo derivado, sin estado inconsistente.
- [x] Validación de rango; solapamientos permitidos con prioridad.
- [x] Aislamiento por usuario.

## Module Structure

```text
backend/src/main/java/com/activaapp/academico/{controller,service,repository,entity,dto}
frontend/src/pages/academico/
```

## Design

- `PeriodoAcademico`: titulo, fecha_inicio, fecha_fin, tipo (`EVALUACION`, `ENTREGA`,
  `OTRO`), usuario.
- `AcademicoService`: CRUD con validación `inicio <= fin`; los solapamientos se permiten y
  el modo aplica prioridad.
- Reglas de modo:
  - `ALERTA` si hoy cae dentro de un período `EVALUACION` o `ENTREGA`.
  - `RECUPERACION` si un período no cubierto por `ALERTA` inicia en ≤3 días o está en curso.
  - `NORMAL` en cualquier otro caso.
- `AcademicoController`: `GET/POST /academico/periodos`, `PUT/DELETE
  /academico/periodos/{id}`, `GET /academico/modo`.

## Phases

1. Tests de validación, solapamiento y cálculo de modo.
2. Entidad, repositorio y migración.
3. Servicio y controlador.
4. Banner de modo y CRUD en el panel.
5. Integración con 004 para mensajes de alerta.

## Testing

- Sin períodos → NORMAL.
- Hoy en EVALUACION → ALERTA.
- Período no crítico en curso o a ≤3 días → RECUPERACION.
- Fechas invertidas → 400.
- Período de otro usuario → 404.
- Períodos solapados → permitido; prevalece ALERTA.

## Risks

| Riesgo | Mitigación |
|--------|------------|
| Reglas de modo no definidas en ERS | Documentadas como supuesto y aisladas en un servicio |
| Fechas sin hora y zona | Comparar con `LocalDate.now(Bogota)` |
| Múltiples períodos activos | Prioridad ALERTA > RECUPERACION > NORMAL |

## Out of Scope

Calendario institucional, sincronización externa y recordatorios de fechas.
