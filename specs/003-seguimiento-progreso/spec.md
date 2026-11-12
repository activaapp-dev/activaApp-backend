# Feature Specification: Seguimiento y Progreso

**Feature Branch**: `003-seguimiento-progreso` · **Status**: Draft

**Input**: ERS §4.3 y RF9–RF11 · Casos de uso Subsistema 3.

## User Scenarios & Testing

### US1 — Resumen semanal general (P1)

1. **Given** registros de la semana actual, **When** abro Seguimiento, **Then** veo el
   porcentaje general de cumplimiento de la semana ISO en curso.
2. **Given** una semana sin registros, **When** consulto, **Then** el porcentaje es 0% sin
   errores.

### US2 — Estadísticas por hábito (P1)

1. **Given** varios hábitos, **When** consulto la semana, **Then** veo cumplidos, esperados
   y porcentaje por cada hábito activo.

### US3 — Historial de 6 meses (P1)

1. **Given** una cuenta con más de 6 meses, **When** consulto historial, **Then** el rango
   abarca exactamente los últimos 6 meses.
2. **Given** una cuenta nueva, **When** consulto historial, **Then** el rango inicia en la
   fecha de registro.
3. **Given** un hábito específico, **When** filtro por hábito, **Then** solo veo sus días.

### Edge Cases

- Registros con fechas duplicadas → se cuentan una sola vez.
- Hábito eliminado con historial → aparece en el historial filtrado, no en "activos".
- Rango solicitado >6 meses → se recorta a la ventana permitida.
- Sin hábitos → respuesta vacía con porcentaje 0.

## Requirements

- **FR-001**: Resumen semanal general con porcentaje y rango de fechas.
- **FR-002**: Desglose semanal por hábito (cumplidos/esperados).
- **FR-003**: Historial máximo 6 meses, clasificando cada día como cumplido/no cumplido.
- **FR-004**: Filtro por hábito o resumen general.
- **FR-005**: Cálculo basado en la programación vigente de cada semana.
- **FR-006**: Zona horaria America/Bogota y semana ISO.

### Key Entities

- Consultas derivadas de **RegistroHabito**, **Habito** y **HabitoProgramacion**.

## Success Criteria

- **SC-001**: Resumen e historial responden <3 s con 6 meses de datos.
- **SC-002**: Los porcentajes coinciden con el cálculo manual en los tests.
- **SC-003**: Nunca se exponen registros de otro usuario.

## Assumptions

- RF12 (comparación mensual) es Ideal y queda fuera del MVP.
- La semana inicia en lunes (ISO-8601).
