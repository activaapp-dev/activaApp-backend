# Feature Specification: Contenidos Educativos

**Feature Branch**: `005-contenidos-educativos` · **Status**: Draft

**Input**: ERS v2.0 §5.1 RF17–RF21 · CU17–CU20 + CU36 · HU-15–HU-19 (Notion).

## User Scenarios & Testing

### US1 — Visualizar microcontenidos por categoría (RF17 / CU17 / HU-15)

1. **Given** microcontenidos activos y visibles, **When** abro Contenidos, **Then** veo tarjetas
   con título, vista previa de `cuerpo`, `categoria_nombre` y `fuente`.
2. **Given** una categoría seleccionada, **When** filtro, **Then** solo se muestran contenidos
   con ese `categoria_id` (Alimentación, Actividad Física, Descanso, Hábitos de estudio).
3. **Given** una categoría sin contenidos, **When** filtro, **Then** "No hay contenidos
   disponibles en esta categoría por el momento.".
4. **Given** un `cuerpo` extenso, **When** veo la tarjeta, **Then** muestra una vista previa y
   el botón "Leer más"; el texto completo está en el detalle. No se almacena `resumen`.
5. **Given** una búsqueda por palabra clave, **When** busco, **Then** veo coincidencias en
   título/cuerpo; sin coincidencias, mensaje informativo.
6. **Given** muchos resultados, **When** navego, **Then** hay paginación y orden por
   `publicado_en` descendente.
7. **Given** red móvil, **When** cargo el listado, **Then** responde en <3 s.

### US2 — Consultar consejos con respaldo científico (RF18 / CU18 / HU-16)

1. **Given** un consejo (`tipo=tip`) o rutina, **When** abro su detalle, **Then** veo título,
   `cuerpo` completo, categoría y `fuente` (OMS, MinSalud u otra reconocida).
2. **Given** un `tip`/`rutina` sin fuente registrada, **When** lo abro, **Then** se muestra una
   nota indicándolo (CU18 FA01); la publicación sin fuente se rechaza en administración.
3. **Given** un contenido inactivo u oculto, **When** intento abrirlo por identificador,
   **Then** 404 y no aparece en el listado.
4. **Given** un estudiante autenticado, **When** consulta, **Then** puede ver los contenidos
   activos y visibles; solo el administrador puede crearlos o editarlos (RF24–RF28, fuera de
   este módulo).

### US3 — Ver contenido motivacional (RF20 / CU20 / HU-18)

1. **Given** el panel principal, **When** hay una frase motivacional activa/visible, **Then** se
   muestra la del día sin bloquear el resto de la pantalla.
2. **Given** que no hay frase motivacional, **When** abro el panel, **Then** se muestra un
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

### US5 — Marcar contenido como visto (RF21 Ideal / CU36 / HU-19) — opcional

1. **Given** un microcontenido, **When** lo marco como visto, **Then** aparece un indicador
   visual persistente y el contenido sigue visible.
2. **Given** un contenido ya visto, **When** lo marco de nuevo, **Then** no se duplica el
   registro ni falla.
3. **Given** un contenido visto, **When** lo desmarco, **Then** el indicador desaparece y el
   contenido sigue visible; la operación es idempotente.
4. **Given** dos estudiantes, **When** uno marca como visto, **Then** el otro no ve ese estado.
5. **Given** un fallo del servidor, **When** marco como visto, **Then** se muestra error y el
   estado no cambia.

### Edge Cases

- `categoria_id` inexistente → 400; categoría válida sin resultados → lista vacía y mensaje.
- `tipo` distinto de `tip`, `rutina` o `frase` → 400.
- `tip`/`rutina` sin fuente → no se publica; si ya existía, el detalle muestra la nota.
- MongoDB no disponible → 503 en listado/detalle; el panel usa fallback motivacional.
- `size` mayor a 50 → se limita o 400.
- Búsqueda vacía → equivale a sin filtro de texto.
- El detalle por ID de un contenido inactivo/oculto siempre es 404.
- Marcar/desmarcar visto o favorito es idempotente; desmarcar visto no elimina el favorito y
  viceversa.
- `visible_estudiantes=false` se comporta como contenido oculto para estudiantes.

## Requirements

- **FR-001**: Listar solo contenidos `activo=true` y `visible_estudiantes=true` (RF17).
- **FR-002**: Filtrar por `categoria_id` y buscar por palabra clave en título/cuerpo (RF17).
- **FR-003**: Paginar y ordenar por `publicado_en` descendente (HU-15 CA9–CA10).
- **FR-004**: Mostrar una vista previa del `cuerpo` en el listado y el texto completo en el
  detalle; no existe el campo `resumen` (HU-15 CA3, CA7).
- **FR-005**: Mostrar `fuente` en el detalle; es obligatoria para `tip` y `rutina` (RF18).
- **FR-006**: Exponer la frase motivacional (`tipo=frase`) activa/visible con fallback local
  (RF20).
- **FR-007**: Persistencia documental en MongoDB `microcontenidos` con índices de
  visibilidad/categoría/fecha y de texto en título/cuerpo (RF17).
- **FR-008**: Favoritos idempotentes, persistentes y aislados por usuario; se guardan en MySQL
  `contenido_visto.favorito` (RF19, opcional).
- **FR-009**: Rutas de administración de contenidos fuera de alcance; estudiantes reciben 403
  (RF24–RF28).
- **FR-010**: Marcado/desmarcado como visto idempotente, persistente y aislado por usuario; se
  guarda en MySQL `contenido_visto.visto_en`; no oculta el contenido (RF21, opcional).
- **FR-011**: `tipo` se limita a `tip`, `rutina` o `frase`; las categorías se leen de la
  colección `categorias` y se referencian por `categoria_id` (RF17).

### Key Entities

- **Microcontenido** (Mongo `microcontenidos`): `id_contenido`, `titulo`, `cuerpo`, `tipo`,
  `categoria_id`, `categoria_nombre`, `fuente`, `activo`, `visible_estudiantes`,
  `publicado_en`, `tags`, `url_media`.
- **Categoría** (Mongo `categorias`): `id_categoria`, `nombre`, `descripcion`, `icono_url`,
  `orden`, `activo`, `total_contenidos`.
- **ContenidoVisto** (MySQL `contenido_visto`): `usuario_id`, `contenido_id`, `visto_en`,
  `favorito`, `favorito_en`; un registro por usuario y contenido.

## Success Criteria

- **SC-001**: El listado responde <3 s con 200 contenidos (RNF11).
- **SC-002**: Ningún contenido inactivo/oculto es visible ni accesible por ID.
- **SC-003**: El 100% de los `tip`/`rutina` mostrados incluye fuente.
- **SC-004**: Los mensajes vacíos coinciden literalmente con CU/HU.
- **SC-005**: La acción de favorito responde <2 s (HU-17 CA9).
- **SC-006**: La acción de visto responde <2 s y el indicador persiste tras recargar.

## Assumptions & Conflicts

- A-8: RF19 es Ideal; se planifica como fase opcional y no bloquea el MVP.
- A-9: RF21 "Marcar contenido como visto" es Ideal y se incorporó a la ERS v2.0 (36 RF);
  se planifica como fase opcional con CU36/HU-19.
- A-7: HU-15 cita "CU#12"; el caso canónico es CU17. HU-18 aparece titulada HU-26 en su
  página; se usa HU-18 por la numeración del ERS/DB.
- La administración de contenidos (RF24–RF28) se implementa en otro módulo; aquí solo se
  consume contenido publicado.
- Las categorías se leen de `categorias`; `categoria_nombre` se denormaliza para lectura.
- `tipo` usa valores en minúscula (`tip`, `rutina`, `frase`) como el modelo de Notion.
- `publicado_en` reemplaza a `creado_en` para el orden del listado.
- `visible_estudiantes` es independiente de `activo`: un contenido puede estar activo pero no
  visible para estudiantes.
- El contenido motivacional se selecciona de forma determinista por fecha Bogotá.

## Traceability

| RF | CU | HU | Endpoint |
|----|----|----|----------|
| RF17 | CU17 | HU-15 | GET /contenidos, GET /contenidos/{id} |
| RF18 | CU18 | HU-16 | GET /contenidos/{id} |
| RF19 | CU19 | HU-17 | /contenidos/favoritos, /contenidos/{id}/favorito |
| RF20 | CU20 | HU-18 (página "HU-26") | GET /contenidos/motivacional |
| RF21 | CU36 | HU-19 | /contenidos/vistos, /contenidos/{id}/visto |
