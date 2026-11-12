# Implementation Plan: Contenidos Educativos

**Branch**: `005-contenidos-educativos` | **Date**: 2026-11-11 | **Spec**: [spec.md](./spec.md)

**Input**: ERS v2.0 RF17–RF20; CU17–CU20; HU-15–HU-18. Contrato canónico en
`../000-producto/contracts/api.md`.

## Summary

Implementar la experiencia de solo lectura de microcontenidos: listado con filtro, búsqueda,
paginación y orden; detalle con fuente científica; contenido motivacional del día; y
favoritos como fase opcional (RF19 Ideal). Los datos viven en MongoDB y solo se exponen
contenidos activos y visibles.

## Technical Context

- **Backend**: Java 17, Spring Boot 3.3.5, Spring Data MongoDB, Validation.
- **Frontend**: React 18, React Router 6, Axios.
- **Storage**: MongoDB `microcontenidos`; MySQL `favoritos` (opcional).
- **Rendimiento**: listado <3 s en red móvil; favorito <2 s.

## Constitution Check

- [x] RF17/RF18/RF20 esenciales; RF19 opcional y aislado.
- [x] Solo lectura para estudiantes; rutas admin fuera de alcance.
- [x] Contenido inactivo/oculto nunca visible ni accesible.
- [x] Fuente obligatoria en consejos.

## Module Structure

```text
backend/src/main/java/com/activaapp/contenido/{controller,service,repository,document,dto}
frontend/src/pages/contenidos/
scripts/seed-microcontenidos.js
```

## Design

### Backend

- `Microcontenido`: título, cuerpo, resumen, categoría, fuente, fuente_url, tipo,
  visibilidad, activo, fechas.
- Repositorio con consultas por categoría/texto, solo activos/visibles, orden descendente y
  paginación.
- `ContenidoService`: listar, detalle, motivacional determinista por fecha Bogotá.
- `ContenidoController`: `GET /contenidos`, `GET /contenidos/{id}`,
  `GET /contenidos/motivacional`; favoritos en fase opcional.
- Seed con fuentes OMS/MinSalud.

### Frontend

- Página Contenidos: tarjetas con resumen ≤150 palabras, "Leer más", filtros, buscador,
  paginación y detalle.
- Tarjeta motivacional en el panel con fallback local.
- Sección de favoritos solo si se habilita F6.

## Phases

1. Tests: visibilidad, filtro, búsqueda, paginación, detalle y fallback.
2. Documento, índices y seed.
3. Servicio y controlador.
4. Página Contenidos y tarjeta motivacional.
5. Fase opcional de favoritos.

## Testing

- Contenido inactivo/oculto no aparece ni se obtiene por ID.
- Filtro por categoría, búsqueda sin resultados y orden descendente.
- Paginación con `page/size` y límite máximo.
- Fuente presente en consejos; nota si falta.
- Mongo caído → 503; panel usa fallback.
- Favoritos: idempotencia y aislamiento (opcional).

## Risks

| Riesgo | Mitigación |
|--------|------------|
| MongoDB no disponible | 503 controlado y fallback motivacional |
| Índices insuficientes | Índices compuestos por visibilidad/categoría/fecha |
| Duplicar contenido en MySQL | Fuente única Mongo; solo favoritos en MySQL |
| A-9 "visto" sin RF | Fuera de alcance y documentado |

## Out of Scope

Administración de contenidos (006), "marcar como visto" y recomendaciones por IA.
