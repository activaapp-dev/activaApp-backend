# Data Model: Administración de Contenidos

Usa la colección `microcontenidos` de `../005-contenidos-educativos/data-model.md` y el
modelo global de `../000-producto/data-model.md`.

## Campos administrados

| Campo | Regla |
|-------|-------|
| titulo | obligatorio, ≤150 |
| cuerpo | obligatorio |
| resumen | calculado, ≤150 palabras |
| categoria | `ALIMENTACION`, `ACTIVIDAD_FISICA`, `DESCANSO`, `ESTUDIO` |
| fuente | obligatoria para TIP/RUTINA/CONSEJO |
| fuente_url | opcional, URL válida |
| tipo | `TIP`, `RUTINA`, `CONSEJO`, `MOTIVACIONAL` |
| visible_estudiantes | booleano, default true |
| activo | booleano, default true |
| creado_por | id/rol del administrador |
| creado_en / actualizado_en | auditoría |

## Reglas

1. `resumen` se recalcula al crear/actualizar el cuerpo.
2. `creadoPor` sale del JWT; no se acepta del cliente.
3. Eliminar borra el documento; desactivar/ocultar no.
4. El listado admin incluye todos; el de estudiante solo activos y visibles.
5. Los índices de 005 se mantienen al actualizar.

## Auditoría

- Guardar `creado_por`, `creado_en`, `actualizado_en`.
- Registrar en logs la acción administrativa sin datos personales de estudiantes.
