# Quickstart: Contenidos Educativos

## Escenarios

1. **Listado** → tarjetas con título, vista previa de `cuerpo`, `categoria_nombre` y `fuente`.
2. **Filtro** por Alimentación → solo ese `categoria_id`; sin resultados → "No hay contenidos
   disponibles en esta categoría por el momento.".
3. **Búsqueda** por palabra clave → coincidencias; sin coincidencias → mensaje informativo.
4. **Cuerpo extenso** → "Leer más"; detalle con texto completo y fuente; sin campo `resumen`.
5. **Inactivo/oculto** por ID → 404; no aparece en el listado.
6. **Paginación/orden** → más recientes por `publicado_en` primero; `page/size` respetados.
7. **Motivacional** → frase del día (`tipo=frase`); sin contenido → mensaje predeterminado;
   Mongo caído → fallback sin bloquear el panel.
8. **Favoritos (opcional)** → doble marcado sin duplicado; desmarcar sin error; aislamiento
   entre estudiantes.
9. **Vistos (opcional)** → marcar/desmarcar sin duplicado; indicador persistente; el contenido
   sigue visible; desmarcar visto no elimina el favorito.

## Pruebas

```bash
mvn -f backend/pom.xml test -Dtest='*Contenido*'
```
