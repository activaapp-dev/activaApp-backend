# Quickstart: Gestión de Hábitos

## Escenarios

1. **Crear** hábito con nombre, categoría y frecuencia, con duración opcional > 0 → aparece
   en activos y "Hábito creado exitosamente.".
2. **Duplicado** → 409 "Ya tienes un hábito con ese nombre.".
3. **Listar** → nombre, categoría y estado del día; sin hábitos, invitación a crear.
4. **Marcar** cumplido → "Cumplimiento registrado."; volver a pulsar desmarca; un solo
   registro por día.
5. **Editar** → "Hábito actualizado correctamente."; el historial sigue intacto.
6. **Eliminar** → confirmación exacta, "Hábito eliminado correctamente.", desaparece de
   activos, se cierra la programación vigente, se desactivan los recordatorios y los
   registros históricos permanecen.
7. **Cancelar** eliminación → el hábito sigue.
8. **Fecha futura** → 400; **hábito ajeno** → 404.

## Pruebas

```bash
mvn -f backend/pom.xml test -Dtest='*Habito*'
```
