# Feature Specification: ActivaApp MVP (módulos esenciales)

**Feature Branch**: `000-producto`

**Created**: 2026-11-11

**Status**: Draft

**Input**: ERS v2.0, Especificación de Casos de Uso v3.0 e Informe General del Sistema
(Notion: Proyecto ActivaApp).

## Contexto

ActivaApp es una aplicación web para estudiantes que busca convertir conocimiento sobre
hábitos saludables en acciones diarias. El MVP cubre los requisitos funcionales
**Esenciales** de los módulos de usuario, hábitos, seguimiento, recordatorios,
contenidos, administración, contexto académico y racha. El asistente de IA (RF22–RF23) y
la comparación mensual (RF12) quedan fuera de esta línea base; los favoritos (RF19) y el
marcado como visto (RF21) son fases opcionales.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Registrarme y acceder (Priority: P1)

Como estudiante quiero crear una cuenta e iniciar sesión para empezar a registrar mis
hábitos, y quiero recuperar mi contraseña si la olvido.

**Why this priority**: RF1–RF3 son precondición global de todos los demás módulos.

**Independent Test**: Registro con correo nuevo devuelve 201 y token; login con esas
credenciales devuelve 200; 5 intentos fallidos bloquean 15 minutos; recuperación envía
un enlace utilizable una sola vez.

**Acceptance Scenarios**:

1. **Given** un correo no registrado, **When** envío el formulario válido, **Then** se crea
   la cuenta ACTIVO/ESTUDIANTE y recibo un JWT.
2. **Given** un correo ya registrado con otra capitalización, **When** intento registrarme,
   **Then** recibo 409 "Este correo ya tiene una cuenta registrada."
3. **Given** 5 intentos fallidos consecutivos, **When** intento de nuevo, **Then** la
   cuenta queda bloqueada 15 minutos y el mensaje es genérico.
4. **Given** un token de recuperación vigente, **When** defino una nueva contraseña,
   **Then** el token queda usado y puedo iniciar sesión con la nueva clave.

---

### User Story 2 - Gestionar mis hábitos y su cumplimiento (Priority: P1)

Como estudiante quiero crear, editar, eliminar y listar hábitos por categoría, y marcar
su cumplimiento diario, para construir mi rutina saludable.

**Why this priority**: Es el núcleo transaccional del producto (RF4–RF8).

**Independent Test**: Un estudiante crea un hábito, lo marca hoy, lo ve en su listado con
estado "cumplido", lo edita sin perder el registro y lo elimina conservando historial.

**Acceptance Scenarios**:

1. **Given** sesión activa, **When** creo un hábito con nombre, categoría, frecuencia y
   duración, **Then** aparece en mi listado con el estado del día.
2. **Given** un hábito activo, **When** marco cumplimiento hoy, **Then** el registro es
   único por hábito y fecha.
3. **Given** un hábito con registros, **When** lo edito o elimino, **Then** los registros
   históricos y la programación anterior se conservan.

---

### User Story 3 - Ver mi progreso (Priority: P1)

Como estudiante quiero ver mi porcentaje de cumplimiento semanal general y por hábito, y
consultar mi historial de los últimos 6 meses.

**Why this priority**: Sin retroalimentación el usuario abandona la app (RF9–RF12; RF12 es
Ideal y opcional).

**Independent Test**: Con registros de prueba, el resumen semanal y el historial reflejan
exactamente los días cumplidos y el rango desde el registro si la cuenta es nueva.

**Acceptance Scenarios**:

1. **Given** registros de la semana, **When** abro Seguimiento, **Then** veo porcentaje
   general y desglose por hábito.
2. **Given** una cuenta con menos de 6 meses, **When** consulto historial, **Then** el
   rango inicia en la fecha de registro.

---

### User Story 4 - Configurar recordatorios y notificaciones (Priority: P2)

Como estudiante quiero definir hora y días por hábito, activar/desactivar notificaciones y
limitar cuántas recibo al día.

**Independent Test**: Creo un recordatorio, cambio el límite diario a 3 y desactivo un
hábito; el sistema respeta esas preferencias en la cola de envío.

**Acceptance Scenarios**:

1. **Given** un hábito, **When** configuro recordatorio con hora y días, **Then** queda
   asociado y activo.
2. **Given** el límite diario alcanzado, **When** vence otro recordatorio, **Then** no se
   envía una sexta notificación (RF16).

---

### User Story 5 - Consumir micro-contenidos (Priority: P2)

Como estudiante quiero ver tips, rutinas y frases breves filtrables por categoría, con
fuente, y recibir mensajes motivacionales; opcionalmente marco favoritos y vistos.

**Independent Test**: La lista se filtra por categoría, solo muestra contenidos activos y
visibles, y los favoritos/vistos se conservan entre sesiones sin ocultar el contenido.

---

### User Story 6 - Administrar contenidos (Priority: P2)

Como administrador quiero crear, editar, eliminar, clasificar y ocultar micro-contenidos,
y que solo mi rol pueda publicarlos (RF24–RF28).

**Independent Test**: Un administrador crea y desactiva un contenido; un estudiante recibe
403 al intentar crear contenidos.

---

### User Story 7 - Adaptar la app a mi calendario académico (Priority: P2)

Como estudiante quiero registrar períodos de evaluación/entrega para que la app active
automáticamente los modos Normal, Alerta o Recuperación y ajuste mensajes y exigencia.

**Independent Test**: Con un período de alta carga activo hoy, el panel muestra el modo
correspondiente y la fecha del próximo cambio; sin períodos muestra Normal.

---

### User Story 8 - Mantener mi racha (Priority: P2)

Como estudiante quiero ver mis días consecutivos y mi récord, recibir alerta si la racha
peligra, un mensaje empático si se rompe y protección durante alta carga académica.

**Independent Test**: Con 3 días consecutivos la racha es 3; un día sin cumplimiento la
rompe salvo que esté dentro de un período protegido.

---

### Edge Cases

- Correo con espacios o mayúsculas: se normaliza (trim + lower) antes de validar/guardar.
- Doble envío del formulario de registro: una sola cuenta (índice UNIQUE + manejo de race).
- Contraseña con 2 de 4 categorías: rechazada; con 3 o 4: aceptada.
- Token de recuperación expirado o ya usado: rechazado con mensaje genérico.
- Registro de cumplimiento duplicado el mismo día: idempotente (upsert por hábito+fecha).
- Período académico que termina hoy: el modo se mantiene hasta el final del día Bogotá.
- Racha con período protegido: no se incrementa ni se rompe durante esos días.
- MongoDB no disponible: los endpoints de contenidos devuelven 503 con mensaje claro; el
  resto del sistema sigue operativo.

## Requirements *(mandatory)*

### Functional Requirements (trazabilidad ERS)

- **FR-001 (RF1)**: Registro con nombre, correo (≤254, normalizado) y contraseña (≥8, 3 de
  4 categorías). Unicidad case-insensitive. Un solo procesamiento ante doble envío.
- **FR-002 (RF2)**: Login con mensaje genérico ante credenciales inválidas; bloqueo 15 min
  tras 5 fallos consecutivos; contador se reinicia al éxito o al cumplirse el bloqueo.
- **FR-003 (RF3)**: Recuperación por token de un solo uso enviado al correo registrado.
- **FR-004 (RF4)**: Crear hábito con nombre, categoría, frecuencia y duración.
- **FR-005 (RF5)**: Marcar cumplimiento diario de hábitos activos.
- **FR-006 (RF6)**: Editar hábito conservando registros y programación histórica.
- **FR-007 (RF7)**: Eliminar hábito (soft delete) conservando historial.
- **FR-008 (RF8)**: Listar hábitos activos con estado de cumplimiento del día.
- **FR-009 (RF9)**: Resumen visual de porcentaje semanal general.
- **FR-010 (RF10)**: Estadísticas semanales por hábito.
- **FR-011 (RF11)**: Historial de los últimos 6 meses, filtrable por hábito.
- **FR-012 (RF12)**: Comparación mensual de progreso de los seis meses calendario anteriores
  (Ideal; fuera de línea base).
- **FR-013 (RF13)**: Recordatorios por hábito con hora y días.
- **FR-014 (RF14)**: Envío de notificaciones push web con permiso del usuario.
- **FR-015 (RF15)**: Activar/desactivar notificaciones global o por hábito.
- **FR-016 (RF16)**: Límite diario de notificaciones (máximo 5, configurable).
- **FR-017 (RF17)**: Micro-contenidos filtrables por categoría.
- **FR-018 (RF18)**: Consejos con fuente de respaldo científico.
- **FR-019 (RF19)**: Marcar/desmarcar microcontenidos como favoritos y acceder a una sección
  dedicada (Ideal; fase opcional).
- **FR-020 (RF20)**: Contenido motivacional.
- **FR-021 (RF21)**: Marcar/desmarcar y persistir microcontenidos como vistos, con indicador
  visual sin ocultarlos (Ideal; fase opcional).
- **FR-022 (RF22)**: Chatbot de consulta sobre hábitos saludables (Ideal; fuera de línea base).
- **FR-023 (RF23)**: Recomendaciones personalizadas por IA (Ideal; fuera de línea base).
- **FR-024 (RF24)**: Administrador crea micro-contenidos con título, cuerpo, categoría y fuente.
- **FR-025 (RF25)**: Administrador edita micro-contenidos.
- **FR-026 (RF26)**: Administrador elimina micro-contenidos.
- **FR-027 (RF27)**: Administrador clasifica, controla visibilidad y activa/desactiva.
- **FR-028 (RF28)**: Solo ADMINISTRADOR puede crear/publicar contenidos.
- **FR-029 (RF29)**: Estudiante agrega, modifica o elimina fechas de su calendario.
- **FR-030 (RF30)**: Activación automática de modo Normal/Alerta/Recuperación.
- **FR-031 (RF31)**: Mensajes adaptativos y reducción de exigencia en alta carga.
- **FR-032 (RF32)**: Panel muestra modo activo y próximo cambio.
- **FR-033 (RF33)**: Contador de racha y récord histórico.
- **FR-034 (RF34)**: Alerta cuando la racha está en riesgo al final del día.
- **FR-035 (RF35)**: Mensaje empático al perder la racha.
- **FR-036 (RF36)**: Protección de racha durante alta carga académica.

### Non-Functional Requirements (resumen)

- RNF2/RNF3: interfaz responsiva y accesible (contraste, teclado).
- RNF5/RNF6: integridad de registros y errores claros sin detalle técnico.
- RNF7/RNF8: JWT 30 min + BCrypt; RNF9: Ley 1581; RNF10: HTTPS.
- RNF11: operaciones principales ≤3 s; reportes ≤10 s.
- RNF14/RNF15: Chrome, Firefox, Edge, Safari; sin instalación.
- RNF16–RNF18: arquitectura modular, Git y documentación técnica.
- RNF20: logs de errores críticos sin PII.
- RNF21/RNF22: despliegue web documentado y cierre de sesión a los 30 min.

### Key Entities

- **Usuario**: cuenta con rol ESTUDIANTE/ADMINISTRADOR y estado.
- **Habito**: rutina personal con categoría, frecuencia y duración.
- **HabitoProgramacion**: versión histórica de la frecuencia de un hábito.
- **RegistroHabito**: cumplimiento de un hábito en una fecha.
- **Recordatorio**: hora y días de aviso por hábito.
- **PreferenciaNotificacion**: interruptor global y límite diario.
- **NotificacionEnviada**: bitácora para respetar el límite diario.
- **PeriodoAcademico**: rango de alta carga del calendario personal.
- **Racha**: contador y récord por estudiante.
- **Microcontenido**: documento Mongo con tipo, categoría, fuente, visibilidad y publicación.
- **Categoria**: catálogo Mongo de categorías de contenidos.
- **ContenidoVisto**: registro MySQL de favorito/visto por usuario y contenido.

## Success Criteria *(mandatory)*

- **SC-001**: Un usuario nuevo completa registro + primer hábito en menos de 3 minutos.
- **SC-002**: El 100% de las reglas de RF1/RF2 (complejidad, bloqueo) están cubiertas por tests.
- **SC-003**: Las consultas semanales e historial responden en <3 s con 6 meses de datos.
- **SC-004**: Ningún endpoint devuelve trazas técnicas ni datos personales en logs.
- **SC-005**: Un administrador publica un contenido y aparece para estudiantes en <1 minuto.

## Assumptions

- El envío real de correos de recuperación se integra después; en dev el token se expone
  solo si `APP_RESET_EXPOSE_TOKEN=true`.
- Las notificaciones push usan Web Push/VAPID; el navegador debe tener permiso y estar abierto.
- La zona horaria de negocio es `America/Bogota`.
- Los micro-contenidos y las categorías viven en MongoDB; favoritos y vistos en MySQL.
- El listado de contenidos no almacena `resumen`; la vista previa se calcula desde `cuerpo`.
- No hay modo invitado ni aplicación móvil nativa.
