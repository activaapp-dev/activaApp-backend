# Quickstart: Administración de Contenidos

## Escenarios

1. **Crear** contenido con título, cuerpo, categoría, fuente y tipo → 201.
2. **Sin fuente** en TIP/RUTINA/CONSEJO → 400.
3. **Editar** cuerpo/fuente → 200 y `actualizado_en` cambia.
4. **Ocultar/desactivar** → sigue en admin, desaparece del listado de estudiantes.
5. **Eliminar** → 204 y desaparece del admin.
6. **Estudiante** en cualquier endpoint admin → 403.
7. **ID inexistente** → 404.
8. **Categoría inválida** → 400.

## Pruebas

```bash
mvn -f backend/pom.xml test -Dtest='*AdminContenido*'
```
