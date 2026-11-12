# Quickstart: Seguimiento y Progreso

## Escenarios

1. **Semana con registros** → porcentaje general y desglose por hábito correctos.
2. **Semana sin registros** → 0% sin error.
3. **Cuenta nueva** → historial inicia en la fecha de registro.
4. **Cuenta con >6 meses** → ventana exacta de 6 meses.
5. **Filtro por hábito** → solo sus días.
6. **Hábito eliminado** → aparece en historial filtrado, no en activos.
7. **Registros duplicados** → se cuentan una vez.
8. **Hábito de otro usuario** → 404, nunca datos ajenos.

## Pruebas

```bash
mvn -f backend/pom.xml test -Dtest='*Seguimiento*'
```
