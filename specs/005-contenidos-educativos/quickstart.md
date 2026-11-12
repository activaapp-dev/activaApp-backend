# Quickstart: Contenidos Educativos

## Escenarios

1. **Listado** → tarjetas con título, resumen, categoría y fuente.
2. **Filtro** por Alimentación → solo esa categoría; sin resultados → "No hay contenidos
   disponibles en esta categoría por el momento.".
3. **Búsqueda** por palabra clave → coincidencias; sin coincidencias → mensaje informativo.
4. **Tarjeta >150 palabras** → "Leer más"; detalle con texto completo y fuente.
5. **Inactivo/oculto** por ID → 404; no aparece en el listado.
6. **Paginación/orden** → más recientes primero; `page/size` respetados.
7. **Motivacional** → contenido del día; sin contenido → mensaje predeterminado; Mongo caído
   → fallback sin bloquear el panel.
8. **Favoritos (opcional)** → doble marcado sin duplicado; desmarcar sin error; aislamiento
   entre estudiantes.

## Pruebas

```bash
mvn -f backend/pom.xml test -Dtest='*Contenido*'
```
