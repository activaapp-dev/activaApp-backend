# Feature Specification: Contenidos Educativos

**Feature Branch**: `005-contenidos-educativos` · **Status**: Draft

**Input**: ERS v2.0 §5.1 RF17–RF20 · CU17–CU20 · HU-15–HU-18 (Notion).

## User Scenarios & Testing

### US1 — Visualizar microcontenidos por categoría (RF17 / CU17 / HU-15)

1. **Given** contenidos activos y visibles, **When** abro Contenidos, **Then** veo tarjetas con
   título, resumen, categoría y fuente.
2. **Given** una categoría seleccionada, **When** filtro, **Then** solo se muestran contenidos
   de esa categoría (Alimentación, Actividad Física, Descanso, Hábitos de estudio).
3. **Given** una categoría sin contenidos, **When** filtro, **Then** "No hay contenidos
   disponibles en esta categoría por el momento.".
4. **Given** una tarjeta de más de 150 palabras, **When** la veo, **Then** muestra un resumen y
   el botón "Leer más".
5. **Given** una búsqueda por palabra clave, **When** busco, **Then** veo coincidencias; sin
   coincidencias, mensaje informativo.
6. **Given** muchos resultados, **When** navego, **Then** hay paginación y orden por fecha de
   creación descendente.
7. **Given** red móvil, **When** cargo el listado, **Then** responde en <3 s.

### US2 — Consultar consejos con respaldo científico (RF18 / CU18 / HU-16)

1. **Given** un consejo, **When** abro su detalle, **Then** veo título, texto completo,
   categoría y fuente (OMS, MinSalud u otra reconocida).
2. **Given** un consejo sin fuente registrada, **When** lo abro, **Then** se muestra una nota
   indicándolo (CU18 FA01); la publicación sin fuente se rechaza en administración.
3. **Given** contenido inactivo u oculto, **When** intento abrirlo por identificador, **Then**
   404 y no aparece en el listado.
4. **Given** un estudiante autenticado, **When** consulta, **Then** puede ver todos los
   consejos activos; solo el administrador puede crearlos o editarlos (RF27, fuera de
   alcance).

### US3 — Ver contenido motivacional (RF20 / CU20 / HU-18)

1. **Given** el panel principal, **When** hay contenido motivacional activo, **Then** se
   muestra el del día sin bloquear el resto de la pantalla.
2. **Given** que no hay contenido motivacional, **When** abro el panel, **Then** se muestra un
   mensaje predeterminado del sistema.
3. **Given** fallo de carga, **When** abro el panel, **Then** se usa el mensaje predeterminado
   sin requerir otra conexión.
4. **Given** un modo académico activo (módulo 8 fuera de alcance), **When** exista, **Then** el
   contenido puede adaptarse mediante un punto de extensión.

### US4 — Favoritos (RF19 Ideal / CU19 / HU-17) — opcional

1. **Given** un contenido, **When** marco favorito, **Then** el ícono cambia y aparece en la
   sección dedicada; marcarlo de nuevo no lo duplica.
2. **Given** un favorito, **When** lo desmarco, **Then** desaparece de la sección sin error.
3. **Given** dos estudiantes, **When** uno marca favoritos, **Then** el otro no los ve.
4. **Given** un fallo del servidor, **When** marco, **Then** se muestra error y el estado no
   cambia.

### Edge Cases

- Categoría inexistente → 400; categoría válida sin resultados → lista vacía y mensaje.
- Contenido sin fuente → no se publica; si ya existía, el detalle muestra la nota.
- MongoDB no disponible → 503 en listado/detalle; el panel usa fallback motivacional.
- `size` mayor a 50 → se limita o 400.
- Búsqueda vacía → equivale a sin filtro de texto.
- El detalle por ID de un contenido inactivo/oculto siempre es 404.

## Requirements

- **FR-001**: Listar solo contenidos `activo=true` y `visible_estudiantes=true` (RF17).
- **FR-002**: Filtrar por categoría y buscar por palabra clave en título/cuerpo (RF17).
- **FR-003**: Paginar y ordenar por `creado_en` descendente (HU-15 CA9–CA10).
- **FR-004**: Mostrar resumen ≤150 palabras y detalle con texto completo (HU-15 CA3, CA7).
- **FR-005**: Mostrar `fuente` y `fuente_url` en consejos (RF18).
- **FR-006**: Exponer contenido motivacional activo con fallback local (RF20).
- **FR-007**: Persistencia documental en MongoDB con índices de visibilidad/categoría/fecha.
- **FR-008**: Favoritos idempotentes, persistentes y aislados por usuario (RF19, opcional).
- **FR-009**: Rutas de administración de contenidos fuera de alcance; estudiantes reciben 403.

### Key Entities

- **Microcontenido** (Mongo): titulo, cuerpo, resumen, categoria, fuente, fuente_url, tipo,
  visible_estudiantes, activo, creado_por, creado_en, actualizado_en.
- **Favorito** (MySQL): usuario_id, contenido_id, created_at.

## Success Criteria

- **SC-001**: El listado responde <3 s con 200 contenidos (RNF11).
- **SC-002**: Ningún contenido inactivo/oculto es visible ni accesible por ID.
- **SC-003**: El 100% de los consejos mostrados incluye fuente.
- **SC-004**: Los mensajes vacíos coinciden literalmente con CU/HU.
- **SC-005**: La acción de favorito responde <2 s (HU-17 CA9).

## Assumptions & Conflicts

- A-8: RF19 es Ideal; se planifica como fase opcional y no bloquea el MVP.
- A-9: "Marcar contenido como visto" no tiene RF en ERS v2.0; queda fuera de alcance.
- A-7: HU-15 cita "CU#12"; el caso canónico es CU17. HU-18 aparece titulada HU-26 en su
  página; se usa HU-18 por la numeración del ERS/DB.
- La administración de contenidos (RF23–RF27) se implementa en otro módulo; aquí solo se
  consume contenido publicado.
- El contenido motivacional se selecciona de forma determinista por fecha Bogotá.

## Traceability

| RF | CU | HU | Endpoint |
|----|----|----|----------|
| RF17 | CU17 | HU-15 | GET /contenidos, GET /contenidos/{id} |
| RF18 | CU18 | HU-16 | GET /contenidos/{id} |
| RF19 | CU19 | HU-17 | /contenidos/favoritos, /contenidos/{id}/favorito |
| RF20 | CU20 | HU-18 (página "HU-26") | GET /contenidos/motivacional |
