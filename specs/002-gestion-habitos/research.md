# Research: Gestión de Hábitos

## Decisiones

### D1. Eliminación lógica

**Decisión**: `eliminado_en` + `activo=false` + cierre de `vigente_hasta`; los registros y
programaciones históricas se conservan.

**Razón**: RF6/RF7 exigen no recalcular porcentajes pasados y mantener el historial para
RF11/RF12. CU07/HU-06 ya están alineados al soft delete; se cierra la programación vigente.

### D2. Programación append-only

**Decisión**: al editar, cerrar `vigente_hasta` de la programación actual y crear una nueva
con `vigente_desde = hoy`.

**Razón**: RF6. Permite calcular esperados por semana sin reescribir el pasado.

### D3. Frecuencia

**Decisión**: solo `DIARIA` y `SEMANAL`; `SEMANAL` exige días ISO 1–7.

**Razón**: CU04/HU-04 definen diaria/semanal. El ERS no menciona otros valores. Se elimina
`PERSONALIZADA` del spec anterior.

### D4. Nombre único

**Decisión**: comparar `nombre_normalizado` (`trim+lower`) entre hábitos no eliminados del
mismo usuario; mensaje "Ya tienes un hábito con ese nombre.".

**Razón**: HU-04 CA3 y HU-05 CA6. MySQL no tiene índice único parcial, se valida en
transacción.

### D5. Cumplimiento

**Decisión**: upsert único por hábito+fecha; `cumplido=false` desmarca; los días sin fila
cuentan como no cumplido en estadísticas.

**Razón**: RF5, CU05 FA01 y HU-07 CA2/CA5.

### D6. Racha por hábito

**Decisión**: `rachas.habito_id` único con FK `fk_racha_habito` a `habitos(id)` en
`ON DELETE RESTRICT` (V4), según la relación 1:1 de RACHA_HABITO en el MCBD.

**Razón**: conserva el histórico de racha cuando el hábito se elimina lógicamente y evita
que un borrado físico elimine la racha.

### D7. Duración del hábito

**Decisión**: `duracion_dias` / `duracionDias` es nullable; si está presente debe ser > 0.
El MCBD se ajusta a `INT NULL` para coincidir con V1 y el data-model local.

**Razón**: V1 ya define la columna como `INT NULL`; exigir `NOT NULL` requeriría backfill y
una migración adicional sin beneficio funcional.

## Conflictos

| ID | Conflicto | Tratamiento |
|----|-----------|-------------|
| A-1 | CU07/HU-06 borraban historial; RF6/RF7 lo conservan | Resuelto: CU07/HU-06 alineados a soft delete |
| B5 | `duracionDias` nullable en MCBD vs regla > 0 local | Resuelto: nullable con > 0 cuando esté presente (D7) |
| B6 | `RACHA_HABITO` en CASCADE vs conservación histórica | Resuelto: FK por hábito en RESTRICT (V4, D6) |
| — | Spec anterior permitía frecuencia PERSONALIZADA | Se limita a DIARIA/SEMANAL |
| — | CU04 no menciona nombre duplicado; HU-04 sí | Se incluye la validación de HU-04 |

## Riesgos

- Concurrencia al crear el mismo nombre: validar dentro de la transacción y capturar
  conflicto.
- Registros con fecha futura: rechazar en servidor, no solo en UI.
- Hábitos eliminados en listados: filtrar siempre por `eliminado_en IS NULL`.
- La página "Refinamiento de Historias — Módulo Gestión de Hábitos" no fue accesible por la
  integración de Notion; no se pudo revisar su contenido.
