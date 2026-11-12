# Research: Gestión de Hábitos

## Decisiones

### D1. Eliminación lógica

**Decisión**: `eliminado_en` + `activo=false`; los registros y programaciones se conservan.

**Razón**: RF6/RF7 exigen no recalcular porcentajes pasados y mantener el historial para
RF11/RF12. CU07/HU-06 piden borrado físico; prevalece el ERS (A-1).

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

## Conflictos

| ID | Conflicto | Tratamiento |
|----|-----------|-------------|
| A-1 | CU07/HU-06 borran historial; RF6/RF7 lo conservan | Prevalece ERS: soft delete |
| — | Spec anterior permitía frecuencia PERSONALIZADA | Se limita a DIARIA/SEMANAL |
| — | CU04 no menciona nombre duplicado; HU-04 sí | Se incluye la validación de HU-04 |

## Riesgos

- Concurrencia al crear el mismo nombre: validar dentro de la transacción y capturar
  conflicto.
- Registros con fecha futura: rechazar en servidor, no solo en UI.
- Hábitos eliminados en listados: filtrar siempre por `eliminado_en IS NULL`.
