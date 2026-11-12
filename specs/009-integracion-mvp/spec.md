# Feature Specification: Cuatro módulos esenciales del MVP

**Feature Branch**: `009-integracion-mvp` · **Status**: Draft

**Input**: ERS v2.0 RF1–RF8 y RF13–RF20 · CU01–CU08 y CU13–CU20 · HU-01–HU-07 y
HU-11–HU-18 (Notion). Especificaciones detalladas: `../001-gestion-usuario`,
`../002-gestion-habitos`, `../004-recordatorios-notificaciones`,
`../005-contenidos-educativos`.

## Scope

| Módulo | RF | CU | HU | Spec |
|--------|----|----|----|------|
| Gestión de Usuario | RF1–RF3 | CU01–CU03 | HU-01–HU-03 | 001 |
| Gestión de Hábitos | RF4–RF8 | CU04–CU08 | HU-04–HU-07 | 002 |
| Recordatorios y Notificaciones | RF13–RF16 | CU13–CU16 | HU-11–HU-14 | 004 |
| Contenidos Educativos | RF17–RF20 | CU17–CU20 | HU-15–HU-18 | 005 |

RF19 (favoritos) es Ideal y se planifica como fase opcional. Quedan fuera: seguimiento,
IA, administración de contenidos, contexto académico, racha y "marcar como visto".

## User Scenarios

### US1 — Cuenta y sesión (P1)

El estudiante se registra con nombre, correo y contraseña, inicia sesión, mantiene la sesión
con refresh token, se bloquea tras 5 fallos y recupera su contraseña por correo. Los mensajes
son los exactos de CU01–CU03/HU-01–HU-03.

### US2 — Hábitos y cumplimiento (P1)

El estudiante crea, lista, edita y elimina hábitos de cuatro categorías, con nombre único y
frecuencia diaria o semanal. Marca o desmarca el cumplimiento del día; el historial y la
programación se conservan siempre.

### US3 — Recordatorios y push (P1)

El estudiante configura mensaje, hora y días por hábito, activa o desactiva notificaciones
global o individualmente, define un límite diario (1–5, default 5) y recibe push web con el
nombre del hábito solo si otorgó permiso. Cada omisión se registra con su motivo.

### US4 — Contenidos educativos (P1)

El estudiante explora microcontenidos activos por categoría, busca por palabra clave, pagina,
lee el detalle con fuente científica y ve el contenido motivacional del día. Los contenidos
inactivos no son visibles ni accesibles. Favoritos (RF19) es opcional.

## Functional Requirements

- **FR-001**: Registro, login, refresh/logout y recuperación según RF1–RF3 y RNF7/RNF22.
- **FR-002**: CRUD de hábitos con soft delete, programación append-only y registro diario
  único según RF4–RF8.
- **FR-003**: Recordatorios, preferencias, límite diario y Web Push según RF13–RF16.
- **FR-004**: Listado, filtro, búsqueda, paginación, detalle, fuente y motivacional según
  RF17, RF18 y RF20.
- **FR-005**: Favoritos idempotentes y aislados por estudiante (RF19, opcional).
- **FR-006**: Todos los mensajes visibles coinciden literalmente con CU/HU.
- **FR-007**: Fechas y conteos diarios en America/Bogota; logs sin PII ni secretos.

## Success Criteria

- **SC-001**: 100% de RF esenciales cubiertos por pruebas automatizadas.
- **SC-002**: Ninguna operación principal supera 3 s (RNF11).
- **SC-003**: El historial de hábitos nunca se pierde al editar o eliminar.
- **SC-004**: El límite diario de notificaciones nunca se excede.
- **SC-005**: Ningún contenido inactivo/oculto es visible para estudiantes.
- **SC-006**: Ningún log contiene contraseñas, tokens, claves push ni datos personales.

## Key Entities

Usuario, RefreshToken, PasswordResetToken, Habito, HabitoProgramacion, RegistroHabito,
Recordatorio, PreferenciaNotificacion, NotificacionEnviada, PushSubscription,
Microcontenido (Mongo) y Favorito.

## Assumptions & Conflicts

Ver `research.md` A-1 a A-10. Resumen: prevalece ERS v2.0; eliminación lógica de hábitos;
límite 1–5; push real en el MVP; favoritos opcional; numeración duplicada de Notion resuelta
por ID de página.

## Out of Scope

RF9–RF12, RF21–RF27, RF28–RF35, aplicación nativa, offline, login social y "marcar como
visto".
