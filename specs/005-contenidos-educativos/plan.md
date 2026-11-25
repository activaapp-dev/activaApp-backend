# Implementation Plan: Contenidos Educativos

**Branch**: `005-contenidos-educativos` | **Date**: 2026-11-11 | **Spec**: [spec.md](./spec.md)

**Input**: ERS v2.0 RF17–RF21; CU17–CU20 + CU36; HU-15–HU-19. Contrato canónico en
`../000-producto/contracts/api.md`.

## Summary

Implementar la experiencia de solo lectura de microcontenidos: listado con filtro, búsqueda,
paginación y orden; detalle con fuente científica; contenido motivacional del día; y las
funciones opcionales de favoritos (RF19) y marcado como visto (RF21). Los contenidos viven en
MongoDB y solo se exponen los activos y visibles; favoritos y vistos se persisten en MySQL.

## Technical Context

- **Backend**: Java 17, Spring Boot 3.3.5, Spring Data MongoDB, Spring Data JPA, Validation.
- **Frontend**: React 18, React Router 6, Axios.
- **Storage**: MongoDB `microcontenidos` y `categorias`; MySQL `contenido_visto` para favoritos
  y vistos (fases opcionales).
- **Rendimiento**: listado <3 s en red móvil; favorito/visto <2 s.

## Constitution Check

- [x] RF17/RF18/RF20 esenciales; RF19/RF21 opcionales y aislados.
- [x] Solo lectura para estudiantes; rutas admin fuera de alcance.
- [x] Contenido inactivo/oculto nunca visible ni accesible.
- [x] Fuente obligatoria en `tip`/`rutina`.
- [x] Categorías por referencia (`categoria_id`) y nombre denormalizado.
- [x] Sin campo `resumen`; la vista previa se calcula desde `cuerpo`.

## Module Structure

```text
backend/src/main/java/com/activaapp/contenido/{controller,service,repository,document,dto}
backend/src/main/java/com/activaapp/contenido/{entity,repository}   # contenido_visto (opcional)
frontend/src/pages/contenidos/
scripts/seed-microcontenidos.js
```

## Design

### Backend

- `Microcontenido`: `id_contenido`, `titulo`, `cuerpo`, `tipo`, `categoria_id`,
  `categoria_nombre`, `fuente`, `activo`, `visible_estudiantes`, `publicado_en`, `tags`,
  `url_media`.
- Repositorio con consultas por `categoria_id`/texto, solo activos/visibles, orden
  `publicado_en` descendente y paginación.
- `ContenidoService`: listar, detalle, motivacional determinista por fecha Bogotá.
- `ContenidoController`: `GET /contenidos`, `GET /contenidos/{id}`,
  `GET /contenidos/motivacional`; favoritos y vistos en fases opcionales.
- Seed con fuentes OMS/MinSalud y categorías desde `categorias`.

### Frontend

- Página Contenidos: tarjetas con vista previa de `cuerpo`, "Leer más", filtros, buscador,
  paginación y detalle.
- Tarjeta motivacional en el panel con fallback local.
- Sección de favoritos y acción "visto" solo si se habilitan las fases opcionales.

## Phases

1. Tests: visibilidad, filtro, búsqueda, paginación, detalle, fallback y visto.
2. Documento, índices y seed de `microcontenidos` y `categorias`.
3. Servicio y controlador de lectura.
4. Página Contenidos y tarjeta motivacional.
5. Fases opcionales de favoritos (RF19) y vistos (RF21).

## Testing

- Contenido inactivo/oculto no aparece ni se obtiene por ID.
- Filtro por `categoria_id`, búsqueda sin resultados y orden por `publicado_en`.
- Paginación con `page/size` y límite máximo.
- Fuente presente en `tip`/`rutina`; nota si falta.
- Mongo caído → 503; panel usa fallback.
- Favoritos: idempotencia, persistencia y aislamiento (opcional).
- Vistos: idempotencia, persistencia, aislamiento y que no oculte el contenido (opcional).

## Risks

| Riesgo | Mitigación |
|--------|------------|
| MongoDB no disponible | 503 controlado y fallback motivacional |
| Índices insuficientes | Índices compuestos por visibilidad/categoría/fecha |
| Duplicar contenido en MySQL | Fuente única Mongo; solo favoritos/vistos en MySQL |
| Fases opcionales RF19/RF21 | Se implementan al final y no bloquean el MVP |
| Categoría inexistente | Validar `categoria_id` contra `categorias` antes de filtrar |

## Out of Scope

Administración de contenidos (006), recomendaciones por IA y cualquier CRUD de contenidos.
