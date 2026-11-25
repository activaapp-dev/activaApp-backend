# Implementation Plan: Administración de Contenidos

**Branch**: `006-administracion-contenidos` | **Date**: 2026-11-11 | **Spec**: [spec.md](./spec.md)

**Input**: ERS v2.0 RF24–RF28. Contrato canónico en `../000-producto/contracts/api.md`.

## Summary

Implementar el CRUD de microcontenidos para el rol ADMINISTRADOR, incluyendo clasificación,
visibilidad y activación sin eliminar. El backend valida el rol en cada endpoint; el panel
administrativo lista también contenidos inactivos/ocultos.

## Technical Context

- **Backend**: Java 17, Spring Boot 3.3.5, Spring Security, Spring Data MongoDB.
- **Frontend**: React 18, tabla y formulario de administración.
- **Storage**: MongoDB `microcontenidos`.
- **Autorización**: `ROLE_ADMINISTRADOR` con `@PreAuthorize`.

## Constitution Check

- [x] RF24–RF28 trazados a la spec y endpoints.
- [x] Control de rol en backend, no solo en UI.
- [x] Fuente obligatoria para `tip`/`rutina`.
- [x] Visibilidad separada de eliminación.

## Module Structure

```text
backend/src/main/java/com/activaapp/contenido/{controller,service,repository,document,dto}
frontend/src/pages/admin/
```

## Design

- `AdminContenidoController`: `GET/POST /admin/contenidos`, `PUT/DELETE
  /admin/contenidos/{id}`, `PATCH /admin/contenidos/{id}/visibilidad`.
- `ContenidoService.crear/actualizar/eliminar`: valida título (≤120), cuerpo (≤1000),
  `categoria_id`, tipo (`tip`/`rutina`/`frase`) y fuente (obligatoria en `tip`/`rutina`);
  denormaliza `categoria_nombre`; asigna `publicado_en` como timestamp del servidor.
- Visibilidad: `visible_estudiantes` y `activo`; desactivar no borra.
- Listado admin incluye inactivos y ocultos; el de estudiante (005) no.

## Phases

1. Tests de 403, validaciones y visibilidad.
2. DTOs y servicio admin.
3. Controlador y seguridad.
4. Página AdminContenidos.
5. Verificación cruzada con 005 (contenido oculto no visible).

## Testing

- Estudiante en cualquier endpoint admin → 403.
- `tip`/`rutina` sin fuente → 400; `frase` sin fuente → 201.
- Desactivar u ocultar → invisible para estudiante, visible para admin.
- Eliminar → desaparece del admin.
- `publicado_en`, `categoria_nombre` y visibilidad correctos; auditoría en logs.

## Risks

| Riesgo | Mitigación |
|--------|------------|
| Rol solo validado en UI | `@PreAuthorize` y pruebas MockMvc |
| Borrado accidental | Confirmación y log de auditoría del administrador |
| Visibilidad no reflejada | Consultas de estudiante siempre filtran |

## Out of Scope

Aprobación por terceros, flujo editorial, gestión de usuarios administradores.
