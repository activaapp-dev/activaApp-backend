# Implementation Plan: Contexto Académico

**Branch**: `007-contexto-academico` | **Date**: 2026-11-11 | **Spec**: [spec.md](./spec.md)

**Input**: ERS v2.0 RF28–RF31. Contrato canónico en `../000-producto/contracts/api.md`.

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

- [x] RF28–RF31 trazados a la spec y endpoints.
- [x] Modo derivado, sin estado inconsistente.
- [x] Validación de solapamiento y rango de fechas.
- [x] Aislamiento por usuario.

## Module Structure

```text
backend/src/main/java/com/activaapp/academico/{controller,service,repository,entity,dto}
frontend/src/pages/academico/
```

## Design

- `PeriodoAcademico`: nombre, fecha_inicio, fecha_fin, tipo (`EVALUACION`, `ENTREGA`,
  `PERIODO`), usuario.
- `AcademicoService`: CRUD con validación `inicio <= fin`, sin solapamiento por tipo y
  cálculo de modo.
- Reglas de modo:
  - `ALERTA` si hoy cae dentro de un período `EVALUACION` o `ENTREGA`.
  - `RECUPERACION` si un `PERIODO` inicia en ≤3 días o está en curso.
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
- PERIODO en curso o a ≤3 días → RECUPERACION.
- Fechas invertidas → 400.
- Período de otro usuario → 404.
- Solapamiento del mismo tipo → 409.

## Risks

| Riesgo | Mitigación |
|--------|------------|
| Reglas de modo no definidas en ERS | Documentadas como supuesto y aisladas en un servicio |
| Fechas sin hora y zona | Comparar con `LocalDate.now(Bogota)` |
| Múltiples períodos activos | Prioridad ALERTA > RECUPERACION > NORMAL |

## Out of Scope

Calendario institucional, sincronización externa y recordatorios de fechas.
