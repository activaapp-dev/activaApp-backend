# Research: Contexto Académico

## Decisiones

### D1. Modo derivado

**Decisión**: no persistir el modo; calcularlo en cada consulta desde los períodos.

**Razón**: evita jobs de transición y estados obsoletos. RF29 solo requiere mostrarlo.

### D2. Prioridad de modos

**Decisión**: ALERTA > RECUPERACION > NORMAL.

**Razón**: una evaluación o entrega hoy es más urgente que la preparación de un período.

### D3. Regla de Recuperación

**Decisión**: `PERIODO` en curso o con inicio a ≤3 días.

**Razón**: el ERS no fija el umbral; el spec del equipo usa 3 días. Se aísla como constante
para ajustarlo sin tocar el resto.

### D4. Validaciones

**Decisión**: `inicio <= fin`, sin solapamiento del mismo tipo por usuario, nombre
obligatorio.

**Razón**: evita ambigüedad al calcular el modo y datos duplicados.

## Conflictos

- El ERS nombra los modos pero no define umbrales; se documenta como supuesto del equipo.
- No hay conflicto con CU/HU del MVP.

## Riesgos

- Cambios de regla: mantener constantes y pruebas parametrizadas.
- Fechas: usar `LocalDate` y zona Bogotá, nunca la zona del servidor.
