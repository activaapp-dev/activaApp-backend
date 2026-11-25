# Implementation Plan: Gestión de Hábitos

**Branch**: `002-gestion-habitos` | **Date**: 2026-11-11 | **Spec**: [spec.md](./spec.md)

**Input**: ERS v2.0 RF4–RF8; CU04–CU08; HU-04–HU-07. Contrato canónico en
`../000-producto/contracts/api.md`.

## Summary

Implementar el núcleo transaccional de hábitos: crear, listar, editar y eliminar
lógicamente hábitos, más el registro diario de cumplimiento. La edición usa programación
append-only y la eliminación conserva registros históricos para RF11/RF12. El frontend
ofrece lista, formulario, confirmación y toggle diario.

## Technical Context

- **Backend**: Java 17, Spring Boot 3.3.5, Spring Data JPA, Validation, Flyway.
- **Frontend**: React 18, React Router 6, Axios.
- **Storage**: MySQL `habitos`, `habito_programaciones`, `registros_habito`, `rachas`;
  FKs de hábito/registro/recordatorio/racha en `ON DELETE RESTRICT` (V3/V4).
- **Zona horaria**: America/Bogota para la fecha de cumplimiento y la ventana de 6 meses.

## Constitution Check

- [x] RF4–RF8 trazados a CU/HU y endpoints.
- [x] Historial inmutable: append-only y soft delete.
- [x] Test-first: idempotencia, historial y autorización por dueño.
- [x] Sin exposición de hábitos de otros usuarios (404).

## Module Structure

```text
backend/src/main/java/com/activaapp/habito/{controller,service,repository,entity,dto}
backend/src/test/java/com/activaapp/habito/
frontend/src/pages/habitos/
```

Convención de tests (módulo): espejar paquete `com.activaapp.<modulo>` en `backend/src/test/java/com/activaapp/<modulo>/`; no mezclar tests de un módulo en la raíz salvo tests transversales/app-wide. Naming: `*IntegrationTest` para MockMvc/contexto Spring, `*UnitTest` para lógica aislada.

## Design

### Backend

- `Habito`: dueño, nombre, nombre normalizado, categoría, frecuencia, días, duración,
  activo, eliminado_en.
- `HabitoProgramacion`: versión de frecuencia/días con `vigente_desde`/`vigente_hasta`.
- `RegistroHabito`: único por hábito+fecha; `cumplido` booleano.
- `RachaHabito`: única por hábito (1:1 con `Habito`); FK en `ON DELETE RESTRICT`.
- `HabitoService`: listar con `cumplido_hoy`; crear con nombre único; editar cerrando la
  programación vigente; eliminar lógicamente y desactivar recordatorios; upsert/toggle de
  cumplimiento.
- `HabitoController`: `GET/POST /habitos`, `PUT/DELETE /habitos/{id}`,
  `PUT /habitos/{id}/registros/{fecha}`, `GET /habitos/{id}/registros`.

### Frontend

- Página Hábitos: tarjetas con nombre, categoría y estado del día; botón de editar/eliminar;
  formulario con validaciones; confirmación exacta de eliminación; estado vacío.

## Phases

1. Tests: creación, duplicado, listado, upsert, historial y soft delete.
2. Entidades, repositorios y migración.
3. `HabitoService` y controlador.
4. Página Hábitos.
5. Integración con 003 (estadísticas) y 004 (recordatorios).

## Testing

- **Ruta**: `backend/src/test/java/com/activaapp/habito/` (paquete espejo de `src/main`).
- **Patrón base**: `@SpringBootTest`, `@AutoConfigureMockMvc`, `@ActiveProfiles("test")`; H2/Flyway perfil test; limpiar datos por FK en `@BeforeEach` cuando no se use `@Transactional`.
- **Comandos**:
  - módulo: `mvn -f backend/pom.xml -Dtest="com.activaapp.habito.*Test" test`
  - clase: `mvn -f backend/pom.xml -Dtest=HabitoUs1IntegrationTest test`
  - suite: `mvn -f backend/pom.xml test`
- **Unitarios**: nombre duplicado case-insensitive, frecuencia semanal sin días, ventana de 6 meses, toggle.
- **Integración**: editar y eliminar no borran `registros_habito` ni programaciones.
- **Seguridad**: hábito de otro usuario → 404; sin token → 401.

## Risks

| Riesgo | Mitigación |
|--------|------------|
| Pérdida de historial al eliminar | Soft delete + prueba de regresión |
| Duplicado de nombre por concurrencia | Transacción y validación en servicio |
| Fechas fuera de zona | `Clock` y `ZoneId` Bogotá |
| Recalcular pasado al editar | Cerrar programación y crear nueva desde hoy |

## Out of Scope

Frecuencia personalizada, recordatorios (004), estadísticas (003), racha (008).
