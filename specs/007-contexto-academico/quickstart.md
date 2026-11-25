# Quickstart: Contexto Académico

## Escenarios

1. **Crear período** válido → aparece en la lista.
2. **Fechas invertidas** → 400.
3. **Períodos solapados** → permitido; prevalece ALERTA.
4. **Sin períodos** → modo NORMAL.
5. **Evaluación hoy** → ALERTA con mensaje.
6. **Período no crítico en curso o a ≤3 días** → RECUPERACION.
7. **Período de otro usuario** → 404.
8. **Editar/eliminar** → el modo se recalcula de inmediato.

## Pruebas

```bash
mvn -f backend/pom.xml test -Dtest='*Academico*'
```
