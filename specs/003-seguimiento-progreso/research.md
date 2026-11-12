# Research: Seguimiento y Progreso

## Decisiones

### D1. Cálculo derivado, sin tabla de agregados

**Decisión**: calcular porcentajes al consultar desde `registros_habito` y
`habito_programaciones`.

**Razón**: el volumen del MVP no justifica agregados persistidos; evita inconsistencias al
editar hábitos. Si el rendimiento degrada, se añade caché incremental.

### D2. Semana ISO

**Decisión**: lunes a domingo, `WeekFields.ISO`, zona America/Bogota.

**Razón**: el spec y las pruebas existentes lo definen; coincide con el calendario
académico.

### D3. Esperados según programación vigente

**Decisión**: contar solo los días en que el hábito estaba programado; si no hay
programación histórica, usar la frecuencia actual.

**Razón**: RF6/RF7 exigen no recalcular el pasado; la programación append-only permite
saber qué regía cada semana.

### D4. Ventana de 6 meses

**Decisión**: historial desde `max(fecha_registro, hoy - 6 meses)`; rangos mayores se
recortan.

**Razón**: restricción del ERS y RF11.

## Conflictos

| ID | Conflicto | Tratamiento |
|----|-----------|-------------|
| — | RF12 es Ideal | Fuera del MVP; se documenta como extensión |

## Riesgos

- Diferencias por zona horaria en el corte del día: usar `Clock` y `ZoneId` inyectables.
- Hábitos eliminados: incluir en historial si tienen registros, excluir de activos.
