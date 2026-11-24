# Implementation Plan: Seguimiento y Progreso

**Branch**: `003-seguimiento-progreso` | **Date**: 2026-11-11 | **Spec**: [spec.md](./spec.md)

**Input**: ERS v2.0 RF9–RF12; CU del Subsistema 3. Contrato canónico en
`../000-producto/contracts/api.md`.

## Summary

Implementar el resumen semanal general y por hábito, y el historial de cumplimiento de los
últimos 6 meses. Los cálculos son derivados de `registros_habito` y de la programación
vigente; no se persiste un agregado. RF12 (comparación mensual) es Ideal y queda fuera.

## Technical Context

- **Backend**: Java 17, Spring Boot 3.3.5, Spring Data JPA.
- **Frontend**: React 18, Axios, gráficos simples con CSS/SVG.
- **Storage**: solo lectura de `habitos`, `habito_programaciones`, `registros_habito`.
- **Zona horaria**: America/Bogota; semana ISO (lunes a domingo).

## Constitution Check

- [x] RF9–RF12 trazados; RF12 (comparación mensual) queda fuera del MVP.
- [x] Cálculos deterministas y probados con datos conocidos.
- [x] Aislamiento por usuario; nunca se exponen registros ajenos.
- [x] Ventana máxima de 6 meses.

## Module Structure

```text
backend/src/main/java/com/activaapp/seguimiento/{controller,service,dto}
frontend/src/pages/seguimiento/
```

## Design

- `SeguimientoService`: calcula semana actual (desde/hasta, porcentaje general, desglose por
  hábito) e historial filtrable por hábito.
- Esperados por hábito: días de la programación vigente en el rango; si no hay programación,
  se usa la frecuencia actual.
- Historial: rango desde `max(fecha_registro, hoy-6 meses)`; cada día se clasifica
  cumplido/no cumplido; los días sin registro cuentan como no cumplido.
- `SeguimientoController`: `GET /seguimiento/semana`, `GET /seguimiento/historial`.

## Phases

1. Tests con datos conocidos (semana, desglose, ventana, filtro).
2. DTOs y consultas de agregación.
3. Servicio y controlador.
4. Página Seguimiento.

## Testing

- Semana sin registros → 0% sin error.
- Registros duplicados → se cuentan una vez.
- Cuenta nueva → rango desde fecha de registro.
- Rango >6 meses → se recorta.
- Hábito eliminado con historial → aparece en historial filtrado, no en activos.

## Risks

| Riesgo | Mitigación |
|--------|------------|
| Divergencia de cálculo | Pruebas con casos manuales y reloj fijo |
| Consultas lentas con 6 meses | Índices por usuario/fecha y agregación en SQL |
| Semana ISO vs calendario | `WeekFields.ISO` y zona Bogotá |

## Out of Scope

RF12 (comparación mensual), exportación de reportes y gráficos avanzados.
