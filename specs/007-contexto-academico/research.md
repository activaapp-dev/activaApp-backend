# Research: Contexto Académico

## Decisiones

### D1. Modo derivado

**Decisión**: no persistir el modo; calcularlo en cada consulta desde los períodos.

**Razón**: evita jobs de transición y estados obsoletos. RF32 solo requiere mostrarlo.

### D2. Prioridad de modos

**Decisión**: ALERTA > RECUPERACION > NORMAL.

**Razón**: una evaluación o entrega hoy es más urgente que la preparación de un período.

### D3. Regla de Recuperación

**Decisión**: un período fuera de `ALERTA` en curso o con inicio a ≤3 días.

**Razón**: el ERS no fija el umbral; el spec del equipo usa 3 días. Se aísla como constante
para ajustarlo sin tocar el resto.

### D4. Validaciones

**Decisión**: `inicio <= fin`, solapamientos permitidos y `titulo` obligatorio.

**Razón**: el spec permite solapamientos y resuelve la ambigüedad con la prioridad de modo;
bloquearlos impediría representar períodos reales que se cruzan.

## Conflictos

- El ERS nombra los modos pero no define umbrales; se documenta como supuesto del equipo.
- No hay conflicto con CU/HU del MVP.

## Riesgos

- Cambios de regla: mantener constantes y pruebas parametrizadas.
- Fechas: usar `LocalDate` y zona Bogotá, nunca la zona del servidor.
