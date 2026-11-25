# Especificaciones de ActivaApp

Índice y convenciones del trabajo spec-driven. La fuente de verdad es el ERS v2.0 y las
páginas de CU/HU de Notion; las contradicciones se documentan, no se silencian.

## Estructura

```text
specs/
├── 000-producto/                  # baseline: visión, arquitectura, contrato global
├── 001-gestion-usuario/           # RF1–RF3
├── 002-gestion-habitos/           # RF4–RF8
├── 003-seguimiento-progreso/      # RF9–RF12
├── 004-recordatorios-notificaciones/ # RF13–RF16
├── 005-contenidos-educativos/     # RF17–RF21
├── 006-administracion-contenidos/ # RF24–RF28
├── 007-contexto-academico/        # RF29–RF32
├── 008-racha-habitos/             # RF33–RF36
└── 009-integracion-mvp/           # integración y E2E de 001, 002, 004 y 005
```

## Contenido por módulo

| Archivo | Propósito |
|---------|-----------|
| `spec.md` | Alcance, escenarios, requisitos y criterios de aceptación |
| `plan.md` | Diseño técnico y fases |
| `research.md` | Decisiones, alternativas y conflictos |
| `data-model.md` | Delta de datos del módulo |
| `contracts/<módulo>.md` | Endpoints, códigos y mensajes exactos |
| `quickstart.md` | Escenarios de validación |
| `tasks.md` | Backlog ejecutable (cuando exista) |

Las convenciones globales viven en `000-producto/contracts/api.md`; el detalle del MVP y su
matriz de trazabilidad en `009-integracion-mvp/contracts/api.md`. Los contratos de módulo son
deltas y no contradicen ninguno de los dos.

## Orden de lectura

1. `000-producto/spec.md` y `000-producto/plan.md`.
2. `009-integracion-mvp/spec.md` para el corte del MVP.
3. El módulo que se vaya a implementar.
4. `000-producto/contracts/api.md` antes de tocar endpoints.

## Reglas

- Un módulo es dueño de sus reglas; `009` solo integra.
- Los mensajes visibles se copian literalmente de CU/HU.
- Fechas y conteos diarios en `America/Bogota`.
- Soft delete de hábitos; historial y programación inmutables.
- Sin PII, tokens ni claves push en logs.
- Los conflictos se registran en `009-integracion-mvp/research.md` (A-1…A-10).

## Estado

| Módulo | Spec | Plan | Research | Data model | Contratos | Quickstart |
|--------|------|------|----------|------------|-----------|------------|
| 000 | Sí | Sí | Sí | Sí | Sí | Sí |
| 001 | Sí | Sí | Sí | Sí | Sí | Sí |
| 002 | Sí | Sí | Sí | Sí | Sí | Sí |
| 003 | Sí | Sí | Sí | Sí | Sí | Sí |
| 004 | Sí | Sí | Sí | Sí | Sí | Sí |
| 005 | Sí | Sí | Sí | Sí | Sí | Sí |
| 006 | Sí | Sí | Sí | Sí | Sí | Sí |
| 007 | Sí | Sí | Sí | Sí | Sí | Sí |
| 008 | Sí | Sí | Sí | Sí | Sí | Sí |
| 009 | Sí | Sí | Sí | Sí | Sí | Sí |

## Flujo Spec Kit

```text
/speckit.specify → /speckit.plan → /speckit.tasks → /speckit.implement
```

Antes de implementar: `plan.md` aprobado, contrato actualizado y pruebas críticas definidas.
