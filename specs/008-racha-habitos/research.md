# Research: Racha de Hábitos

## Decisiones

### D1. Racha diaria global

**Decisión**: un día cuenta si el usuario cumple al menos un hábito activo ese día.

**Razón**: el ERS habla de racha del estudiante, no por hábito. Es simple de explicar y
evita múltiples contadores.

### D2. Fuente de verdad en registros

**Decisión**: `rachas` es caché; el cálculo siempre puede reconstruirse desde
`registros_habito` y las protecciones.

**Razón**: evita drift y permite reparar datos.

### D3. Protección de día

**Decisión**: una protección por día, solo el día actual, idempotente; conserva la racha
aunque no haya cumplimiento.

**Razón**: funcionalidad de continuidad; se acota para evitar abuso.

### D4. Alerta de riesgo

**Decisión**: a las 20:00 Bogotá, si no hay cumplimiento ni protección, enviar
`RACHA_EN_RIESGO` mediante 004.

**Razón**: RF14 y el límite diario de RF16. El tipo y la fecha evitan duplicados.

## Conflictos

- El ERS no fija la hora de la alerta; se adopta 20:00 como supuesto configurable.
- La protección no está descrita en el ERS; se documenta como extensión del spec.

## Riesgos

- Proteger un día ya cumplido: no debe consumir protección; validar primero.
- Cambios de zona: usar siempre Bogotá.
- Alertas duplicadas: consultar la bitácora por tipo+fecha antes de enviar.
