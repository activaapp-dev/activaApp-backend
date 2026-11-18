# Feature Specification: Gestión de Hábitos

**Feature Branch**: `002-gestion-habitos` · **Status**: Draft

**Input**: ERS v2.0 §5.1 RF4–RF8 · CU04–CU08 · HU-04–HU-07 (Notion).

## User Scenarios & Testing

### US1 — Crear y listar hábitos (RF4, RF8 / CU04, CU08 / HU-04)

1. **Given** sesión activa, **When** creo un hábito con nombre, categoría y frecuencia, con
   duración opcional > 0, **Then** 201, mensaje "Hábito creado exitosamente." y aparece de
   inmediato en activos.
2. **Given** un campo obligatorio faltante, **When** guardo, **Then** se resalta el campo y
   se indica que es requerido.
3. **Given** un nombre ya usado en mi cuenta, **When** guardo, **Then** 409 "Ya tienes un
   hábito con ese nombre.".
4. **Given** hábitos activos, **When** abro el listado, **Then** veo nombre, categoría y
   estado del día (pendiente/cumplido).
5. **Given** que no tengo hábitos, **When** abro el listado, **Then** se muestra un mensaje
   invitándome a crear el primero.
6. **Given** el formulario abierto, **When** cancelo, **Then** no se guarda ningún dato.

### US2 — Registrar cumplimiento diario (RF5 / CU05 / HU-07)

1. **Given** un hábito activo, **When** lo marco cumplido hoy, **Then** se crea un registro
   único para hábito+fecha y veo "Cumplimiento registrado.".
2. **Given** un registro ya existente, **When** vuelvo a pulsar, **Then** se desmarca
   (CU05 FA01) sin crear un segundo registro.
3. **Given** un registro, **When** consulto la semana, **Then** el porcentaje se actualiza y
   los días sin registro cuentan como "No cumplido".
4. **Given** fallo de conexión, **When** marco, **Then** "No se pudo registrar el
   cumplimiento. Intenta de nuevo." y puedo reintentar.

### US3 — Editar hábito (RF6 / CU06 / HU-05)

1. **Given** un hábito, **When** abro editar, **Then** el formulario muestra sus datos
   actuales.
2. **Given** cambios válidos, **When** guardo, **Then** "Hábito actualizado correctamente."
   y el historial de cumplimiento no se elimina ni se reinicia.
3. **Given** un nombre que coincide con otro hábito, **When** guardo, **Then** 409 "Ya tienes
   un hábito con ese nombre.".
4. **Given** el formulario, **When** cancelo, **Then** se descartan los cambios.

### US4 — Eliminar hábito (RF7 / CU07 / HU-06)

1. **Given** un hábito, **When** elijo eliminar, **Then** veo "¿Estás seguro de que deseas
   eliminar este hábito? Esta acción no se puede deshacer.".
2. **Given** la confirmación, **When** confirmo, **Then** 204, "Hábito eliminado
   correctamente.", desaparece de activos, se cierra la programación vigente y sus
   recordatorios quedan inactivos.
3. **Given** la confirmación, **When** cancelo, **Then** el hábito permanece.
4. **Given** un hábito eliminado, **When** se consultan reportes históricos, **Then** sus
   registros y programación siguen disponibles (A-1).

### Edge Cases

- Frecuencia `SEMANAL` sin días → 400; `DIARIA` con días → se ignoran o 400.
- Duración ausente → se acepta; duración ≤ 0 → 400.
- Nombre vacío, solo espacios o >120 → 400.
- Editar/eliminar/marcar hábito de otro usuario → 404.
- Marcar un hábito eliminado → 404.
- Fecha futura o fuera de la ventana de 6 meses → 400.
- El nombre duplicado se evalúa sin distinguir mayúsculas/espacios.

## Requirements

- **FR-001**: CRUD de hábitos por estudiante dueño; `usuario_id` sale del JWT.
- **FR-002**: Categorías `ALIMENTACION`, `ACTIVIDAD_FISICA`, `DESCANSO`, `ESTUDIO`.
- **FR-003**: Frecuencia `DIARIA` o `SEMANAL`; días ISO 1–7 obligatorios en semanal (D7).
- **FR-004**: Registro único por hábito+fecha con upsert y desmarcado (RF5).
- **FR-005**: Edición append-only de programación; no recalcula el pasado (RF6).
- **FR-006**: Eliminación lógica (`eliminado_en`, `activo=false`, cierre de
  `vigente_hasta`); conserva registros y programación histórica (RF7, A-1).
- **FR-007**: Listado de activos con `cumplido_hoy` (RF8).
- **FR-008**: Nombre único por usuario entre hábitos no eliminados.

### Key Entities

- **Habito**: id, usuario, nombre, nombre_normalizado, categoría, frecuencia, días,
  duración, activo, eliminado_en.
- **HabitoProgramacion**: hábito, frecuencia, días, vigente_desde, vigente_hasta.
- **RegistroHabito**: hábito, usuario, fecha, cumplido, registrado_en.

## Success Criteria

- **SC-001**: Crear hábito y marcarlo toma <1 minuto.
- **SC-002**: El 100% de ediciones y eliminaciones conserva los registros históricos.
- **SC-003**: El listado responde <3 s con 50 hábitos.
- **SC-004**: Los mensajes coinciden literalmente con CU/HU.

## Assumptions & Conflicts

- A-1: resuelto; CU07/HU-06 alineados al ERS (RF6/RF7): soft delete, cierre de la
  programación vigente y recordatorios inactivos.
- A-2: resuelto; `duracionDias` es nullable con regla > 0 cuando esté presente; MCBD ajustado.
- A-3: resuelto; la racha por hábito usa `rachas.habito_id` único con FK en `ON DELETE RESTRICT` (V4).
- La fecha de negocio se calcula en America/Bogota.
- Un estudiante puede tener varios hábitos por categoría, pero no dos con el mismo nombre.
- El listado no incluye eliminados.

## Traceability

| RF | CU | HU | Endpoint |
|----|----|----|----------|
| RF4 | CU04 | HU-04 | POST /habitos |
| RF5 | CU05 | HU-07 | PUT /habitos/{id}/registros/{fecha} |
| RF6 | CU06 | HU-05 | PUT /habitos/{id} |
| RF7 | CU07 | HU-06 | DELETE /habitos/{id} |
| RF8 | CU08 | — | GET /habitos |
