# Research: Racha de Hábitos

## Decisiones

### D1. Racha diaria global

**Decisión**: un día cuenta si el usuario cumple al menos un hábito activo ese día.

**Razón**: el ERS habla de racha del estudiante, no por hábito. Es simple de explicar y
evita múltiples contadores.

### D2. Fuente de verdad en registros

**Decisión**: `rachas` es caché; el cálculo siempre puede reconstruirse desde
`registros_habito` y `periodos_academicos`.

**Razón**: evita drift y permite reparar datos.

### D3. Protección derivada del calendario académico

**Decisión**: `protegida_hasta` se deriva del fin de un período `EVALUACION`/`ENTREGA`
vigente; el endpoint solo acepta ese valor, es idempotente y no permite fechas arbitrarias.

**Razón**: RF36 pide protección durante alta carga académica, no una acción manual del
estudiante.

### D4. Alerta de riesgo

**Decisión**: a las 20:00 Bogotá, si no hay cumplimiento ni protección, enviar
`RACHA_RIESGO` mediante 004.

**Razón**: RF14 y el límite diario de RF16. El tipo y la fecha evitan duplicados.

## Conflictos

- El ERS no fija la hora de la alerta; se adopta 20:00 como supuesto configurable.

## Riesgos

- Solicitar `hasta` fuera del período vigente: rechazar con 400.
- Cambios de zona: usar siempre Bogotá.
- Alertas duplicadas: consultar la bitácora por tipo+fecha antes de enviar.
