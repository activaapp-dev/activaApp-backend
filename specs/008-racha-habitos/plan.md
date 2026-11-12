# Implementation Plan: Racha de Hábitos

**Branch**: `008-racha-habitos` | **Date**: 2026-11-11 | **Spec**: [spec.md](./spec.md)

**Input**: ERS v2.0 RF32–RF35 y RF14 (alerta). Contrato canónico en
`../000-producto/contracts/api.md`.

## Summary

Implementar el cálculo y la visualización de la racha diaria, la protección de un día y la
alerta de riesgo al final del día. La racha se calcula desde `registros_habito`; se cachea en
`rachas` para consulta rápida y se recalcula al registrar o proteger. La alerta reutiliza el
motor de notificaciones de 004.

## Technical Context

- **Backend**: Java 17, Spring Boot 3.3.5, JPA.
- **Frontend**: React 18, indicador de racha y acción "proteger día".
- **Storage**: MySQL `rachas` y `registros_habito`.
- **Zona horaria**: America/Bogota; el día cierra a las 23:59.

## Constitution Check

- [x] Racha derivada y auditable desde registros.
- [x] Protección limitada y explícita.
- [x] Alerta respeta el límite diario de 004.
- [x] Aislamiento por usuario.

## Module Structure

```text
backend/src/main/java/com/activaapp/racha/{controller,service,repository,entity,dto}
frontend/src/components/racha/
```

## Design

- `Racha`: usuario, dias_actuales, mejor_racha, ultima_fecha, protegida_hasta.
- `RachaService.calcular(usuario)`: recorre días hacia atrás; un día cuenta si tiene al menos
  un `registro_habito.cumplido=true`; un día protegido también cuenta; se detiene en el
  primer día sin cumplimiento ni protección.
- `protegerDia(usuario)`: marca el día actual como protegido; no duplica; no permite
  proteger días futuros ni más de una vez el mismo día.
- `RachaController`: `GET /racha`, `POST /racha/proteger`.
- Alerta: si a las 20:00 no hay cumplimiento, 004 envía `RACHA_EN_RIESGO` respetando el
  límite.

## Phases

1. Tests de cálculo, protección y límites.
2. Entidad, repositorio y migración.
3. Servicio y controlador.
4. Componente de racha.
5. Integración con 004 para la alerta.

## Testing

- Sin registros → racha 0.
- Un día cumplido → 1; días consecutivos → N.
- Día sin cumplimiento → corta la racha.
- Día protegido → conserva la racha.
- Proteger dos veces → idempotente.
- Otro usuario → 404.
- Alerta no supera el límite diario.

## Risks

| Riesgo | Mitigación |
|--------|------------|
| Racha inconsistente con registros | Recalcular desde la fuente; caché solo lectura |
| Protección abusiva | Una por día y sin futuro |
| Doble alerta | Bitácora de 004 y tipo único por día |
| Zona horaria | `LocalDate.now(Bogota)` |

## Out of Scope

Rachas por hábito individual, recompensas y ranking social.
