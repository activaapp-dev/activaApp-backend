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

### D8. Lista vacía

**Decisión**: `GET /habitos` responde `200 []`; la invitación la muestra el frontend con el
texto de CP8; la API no incluye un campo `mensaje`.

**Razón**: el ERS/HU definen el mensaje, no un campo de respuesta; CP8 fija el literal.

### D9. Porcentaje semanal

**Decisión**: el módulo 002 no calcula porcentajes; expone `cumplido_hoy` y registros. El
cálculo semanal es `cumplidos / esperados` según la programación vigente de la semana ISO;
los días sin registro cuentan como no cumplido.

**Razón**: RF9/RF10 y CP8 describen el indicador en seguimiento, fuera de este módulo.

### D10. Frecuencia, días y nombre

**Decisión**: `dias_semana` es CSV ISO ordenado y sin duplicados: `""` en `DIARIA`,
`1,3,5` en `SEMANAL`; `DIARIA` con días → 400. El duplicado usa exactamente
`lower(trim(nombre))` entre hábitos no eliminados del mismo usuario y conserva espacios
internos.

**Razón**: `data-model.md` y CP4.2; el contrato debe ser determinista para front y pruebas.

### D11. Ventana de fecha y eliminados

**Decisión**: registros dentro de `[hoy.minusMonths(6), hoy]` en America/Bogota; fuera de
rango → 400. El front usa hoy por defecto y puede hacer backdating. `PUT` de registros da
404 para hábito eliminado; `GET` de registros permite el historial del hábito propio
eliminado y limita el rango a 6 meses.

**Razón**: RF11 y HU-07; conservar el historial exige poder consultarlo tras el soft delete.

## Conflictos

| ID | Conflicto | Tratamiento |
|----|-----------|-------------|
| A-1 | CU07/HU-06 borraban historial; RF6/RF7 lo conservan | Resuelto: CU07/HU-06 alineados a soft delete |
| B5 | `duracionDias` nullable en MCBD vs regla > 0 local | Resuelto: nullable con > 0 cuando esté presente (D7) |
| B6 | `RACHA_HABITO` en CASCADE vs conservación histórica | Resuelto: FK por hábito en RESTRICT (V4, D6) |
| — | Spec anterior permitía frecuencia PERSONALIZADA | Se limita a DIARIA/SEMANAL |
| — | CU04 no menciona nombre duplicado; HU-04 sí | Se incluye la validación de HU-04 |
| — | `DELETE` 204 con mensaje en el body | Resuelto: 204 sin body; mensaje en el front |
| — | HU-07 fecha automática vs `{fecha}` explícita | Resuelto: front envía hoy por defecto y admite backdating de 6 meses |
| — | `POST /habitos/{id}/registros` vs `PUT .../{fecha}` | Resuelto: contrato canónico `PUT .../{fecha}` |

## Riesgos

- Concurrencia al crear el mismo nombre: validar dentro de la transacción y capturar
  conflicto.
- Registros con fecha futura: rechazar en servidor, no solo en UI.
- Hábitos eliminados en listados: filtrar siempre por `eliminado_en IS NULL`.
- La página "Refinamiento de Historias — Módulo Gestión de Hábitos" no fue accesible por la
  integración de Notion; no se pudo revisar su contenido.
- Backdating: validar siempre el rango en servidor y no recalcular programaciones pasadas.
