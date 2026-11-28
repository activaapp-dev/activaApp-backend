# Implementation Plan: Integración del MVP

**Branch**: `009-integracion-mvp` | **Date**: 2026-11-11 | **Spec**: [spec.md](./spec.md)

**Input**: Planes de `001-gestion-usuario`, `002-gestion-habitos`,
`004-recordatorios-notificaciones` y `005-contenidos-educativos`; convenciones en
`../000-producto/contracts/api.md` y detalle MVP en `contracts/api.md`.

## Summary

Integrar los cuatro módulos esenciales en un MVP desplegable y verificar los flujos que
cruzan módulos: sesión → hábitos → recordatorios, eliminación de hábito → historial y
recordatorios, y contenidos → panel. Este plan no redefine reglas de módulo; coordina
migraciones, seguridad, contratos, pruebas E2E y criterios de salida.

## Technical Context

- **Stack**: Java 17, Spring Boot 3.3.5, MySQL 8, MongoDB 7; React 18 + Vite 5.
- **Despliegue**: backend JAR + frontend estático; Docker Compose para desarrollo.
- **Zona horaria**: America/Bogota en todos los cálculos.
- **Contrato**: `/api/v1`, errores `{code,message,details}`, OpenAPI.

## Constitution Check

- [x] Cada módulo tiene spec, plan y contrato propios.
- [x] Este plan solo cubre integración y criterios de salida.
- [x] Seguridad y autorización por dueño verificadas de extremo a extremo.
- [x] Pruebas E2E sobre los mensajes exactos de Notion.

## Integration Structure

```text
backend/src/main/java/com/activaapp/
├── common/{api,config,security}
├── usuario/
├── habito/
├── recordatorio/{...,push}
└── contenido/

frontend/src/
├── context/AuthContext.jsx
├── services/api.js
├── components/{Layout,Guards}
└── pages/{auth,dashboard,habitos,recordatorios,contenidos}
```

## Cross-Module Flows

### F-A. Sesión y autorización

1. Registro/login → access 30 min + refresh 7 días rotativo.
2. Toda petición privada usa el id del JWT; nunca un id del cuerpo.
3. Recurso de otro usuario → 404; `/admin/**` con estudiante → 403.
4. Inactividad de 30 min → logout y refresh revocado.

### F-B. Hábito → recordatorio

1. Crear hábito habilita configurar recordatorios.
2. Editar hábito no altera recordatorios existentes.
3. Eliminar hábito (soft delete) desactiva sus recordatorios en la misma transacción.
4. El scheduler nunca envía recordatorios de hábitos eliminados o inactivos.

### F-C. Hábito → seguimiento

1. Los registros de cumplimiento alimentan el historial y la racha.
2. Editar o eliminar un hábito no borra registros ni programaciones.
3. Los cálculos usan la programación vigente, no la actual.

### F-D. Contenidos → panel

1. El panel muestra el motivacional del día con fallback local.
2. Mongo caído no bloquea login, hábitos ni recordatorios; contenidos devuelven 503.
3. Un contenido oculto/inactivo no aparece en listados ni por ID.

### F-E. Notificaciones y límites

1. Un solo motor de envío y una sola bitácora para recordatorios y alertas de racha.
2. El límite diario 1–10 se aplica a todo envío `ENVIADA` del día Bogotá.
3. Las omisiones se registran con motivo y no consumen el límite.

## Phase Plan

### F0. Fundacional

- `ActivaAppApplication`, perfiles, reloj Bogotá, errores globales.
- Seguridad JWT + refresh + roles + CORS.
- Migración `V2__auth_refresh_and_habits.sql` y verificación de `V1`.
- Mongo, índices y seed; OpenAPI; Docker Compose.

**Salida**: arranque limpio, migraciones aplicadas, Swagger y login semilla.

**Estado**: backend completado y probado (`mvn test`, 11 pruebas); scaffolding frontend
pendiente de crear `frontend/`.

### F1. Módulo 001 — Usuario

Implementar según `../001-gestion-usuario/plan.md`.

**Salida**: alta, sesión, bloqueo y recuperación con mensajes exactos.

### F2. Módulo 002 — Hábitos

Implementar según `../002-gestion-habitos/plan.md`.

**Salida**: CRUD, cumplimiento e historial verificables.

### F3. Módulo 004 — Recordatorios

Implementar según `../004-recordatorios-notificaciones/plan.md`.

**Salida**: push real, preferencias, límite y bitácora.

### F4. Módulo 005 — Contenidos

Implementar según `../005-contenidos-educativos/plan.md`.

**Salida**: listado, detalle, motivacional y fallback.

### F5. Endurecimiento y E2E

- Recorridos completos en navegador y API.
- Pruebas de contrato, seguridad, zona horaria y límites.
- Revisión de logs sin PII, tokens ni claves push.
- Accesibilidad y responsive de las pantallas principales.

**Salida**: MVP aceptado contra los criterios de `spec.md`.

### F6. Favoritos (opcional)

RF19 Ideal; no bloquea F0–F5.

### F7. Marcado como visto (opcional)

RF21 Ideal; no bloquea F0–F5. Comparte `contenido_visto` con F6.

## Dependencies

```text
F0 → F1 → F2 → F3
F0 → F4
F3 y F4 pueden solaparse
F2 → F5; F3 → F5; F4 → F5
F5 → F6 (opcional)
F5 → F7 (opcional)
```

## E2E Scenarios

1. Registro → login → crear hábito → marcar cumplimiento → ver historial.
2. Configurar recordatorio → recibir push → desmarcar/omitir según límite.
3. Eliminar hábito → desaparece de activos, historial intacto, recordatorio inactivo.
4. Login con 5 fallos → bloqueo 15 min → recuperación → nueva contraseña.
5. Filtrar/buscar contenidos → detalle con fuente → motivacional en panel.
6. Estudiante intenta `/admin/contenidos` → 403.
7. Usuario A intenta hábito/recordatorio de B → 404.
8. Mongo caído → contenidos 503, resto del MVP operativo.
9. Reinicio de límite a las 00:00 Bogotá.
10. Refresh expirado/reutilizado → sesión revocada y nuevo login.

## Non-Functional Gates

| Criterio | Verificación |
|----------|--------------|
| RNF11 <3 s | Prueba de carga básica en endpoints principales |
| RNF12 50 concurrentes | Smoke de concurrencia en login y listados |
| RNF7/RNF22 | Access 30 min, refresh 7 días, inactividad 30 min |
| Ley 1581 | Sin PII en logs; datos mínimos |
| Responsive | 360 px, 768 px y 1280 px |
| Contrato | Mensajes literales de CU/HU |

## Migration Coordination

- `V1__schema.sql`: base existente (11 tablas).
- `V2__auth_refresh_and_habits.sql` (aplicada): refresh tokens, normalización de hábitos,
  mensaje de recordatorio, estado/motivo de notificaciones, suscripciones y `favoritos`.
  No editar esta migración.
- `V3__contenido_visto.sql` (prevista): crea/evoluciona `contenido_visto` y migra
  `favoritos`; añade `visto_en`, `favorito_en` e índices.
- Cada migración es idempotente en entorno limpio y probada con Flyway.

## Risks

| Riesgo | Mitigación |
|--------|------------|
| Reglas de módulo divergentes | Cada módulo es dueño de su spec; 009 solo integra |
| Migraciones fuera de orden | Una sola V2 revisada y probada desde cero |
| Push no entregado | Bitácora de omisiones y fallback documentado |
| Límite duplicado entre 004 y 008 | Un solo `NotificacionService` compartido |
| Logs con secretos | Revisión y pruebas de logging |

## Out of Scope

Módulos 003, 006, 007 y 008 fuera del MVP; favoritos y vistos solo como F6/F7 opcionales;
app nativa, offline y login social.
