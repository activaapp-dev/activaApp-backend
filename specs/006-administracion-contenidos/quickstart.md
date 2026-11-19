# Quickstart: Administración de Contenidos

## Escenarios

1. **Crear** contenido con título, cuerpo, `categoria_id`, tipo (`tip`/`rutina`/`frase`) y
   fuente → 201; `publicado_en` y `categoria_nombre` asignados por el servidor.
2. **Sin fuente** en `tip`/`rutina` → 400; `frase` sin fuente → 201.
3. **Editar** cuerpo, categoría o fuente → 200 y `publicado_en` se conserva.
4. **Ocultar/desactivar** → sigue en admin, desaparece del listado de estudiantes.
5. **Eliminar** → 204 y desaparece del admin.
6. **Estudiante** en cualquier endpoint admin → 403.
7. **ID inexistente** → 404.
8. **`categoria_id` inválido** → 400.

## Pruebas

```bash
mvn -f backend/pom.xml test -Dtest='*AdminContenido*'
```
