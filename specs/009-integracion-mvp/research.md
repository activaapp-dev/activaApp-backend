# Research: Módulos Usuario, Hábitos, Recordatorios y Contenidos

**Fecha**: 2026-11-11 · **Fuente**: Notion "Proyecto ActivaApp"

## Fuentes consultadas

| Documento | Página Notion | Uso |
|-----------|---------------|-----|
| ERS v2.0 (03/Jul/2026) | `c95b8f2df86f8242a0420144872a328b` | Requisitos normativos RF1–RF21, RNF7, RNF11, RNF22, restricciones |
| Casos de Uso | `88bb8f2df86f8256aea8814248b532f6` | Flujos CU01–CU08, CU13–CU20 y CU36 |
| Historias de Usuario | `351b8f2d-f86f-8148-8c6b-000b56c7a154` | Criterios de aceptación y pesos |
| Manual Técnico | `036b8f2df86f828ab5e101babc8906e3` | Stack y arquitectura |
| Informe General | `23eb8f2df86f82cca494811970ca3076` | Contexto |

## Jerarquía documental aplicada

1. **ERS v2.0** es el documento normativo y la versión más reciente.
2. Los **Casos de Uso** detallan flujos, pero están marcados "Pendiente" y son anteriores.
3. Las **HU** detallan criterios de aceptación; algunas fueron creadas después del ERS.

Cuando ERS y CU/HU se contradicen, prevalece el ERS y la contradicción se registra en
`## Conflictos y aclaraciones`. Ninguna contradicción se resuelve en silencio.

## Hallazgos por módulo

### Gestión de Usuario (RF1–RF3; CU01–CU03; HU-01–HU-03)

- Registro: nombre completo, correo y contraseña; confirmación de contraseña obligatoria.
- Correo: formato válido, máximo 254 caracteres, `trim` + minúsculas, unicidad
  case-insensitive.
- Contraseña: mínimo 8 caracteres y al menos 3 de 4 categorías (mayúscula, minúscula,
  número, especial).
- Mensajes exactos: "Este campo es obligatorio.", "Ingresa un correo electrónico válido.",
  "La contraseña debe tener al menos 8 caracteres e incluir al menos 3 de las 4 categorías:
  mayúsculas, minúsculas, números y caracteres especiales.", "Este correo ya tiene una cuenta
  registrada.", "Las contraseñas no coinciden", "No pudimos completar el registro. Intenta
  nuevamente."
- Registro exitoso: crea cuenta, inicia sesión automáticamente y redirige al panel (HU-01
  CA5). Doble envío: una sola cuenta y una sola sesión (HU-01 CA7, RF1).
- Login: mensaje genérico "Usuario o contraseña inválidos."; campos vacíos "Complete todos
  los campos."; correo inválido "Ingrese un correo electrónico válido."; 5 fallos
  consecutivos → bloqueo 15 min con "Demasiados intentos fallidos. Intente de nuevo en 15
  minutos."; el contador se reinicia al éxito o al expirar el bloqueo (HU-02 CA7, RF2).
- Sesión: 30 minutos de inactividad (HU-02 CA6, RNF22). RNF7 exige JWT de 30 minutos **con
  refresh token**; CU02 también lo menciona.
- Recuperación: enlace de un solo uso, vigencia 30 min; "Te enviamos un enlace a tu correo
  para restablecer tu contraseña."; correo inexistente "No encontramos una cuenta con ese
  correo"; enlace vencido "Este enlace ha expirado. Solicita uno nuevo."; éxito "Contraseña
  actualizada correctamente." (HU-03 CA3–CA6, CU03).

### Gestión de Hábitos (RF4–RF8; CU04–CU08; HU-04–HU-07)

- Crear: nombre, categoría, frecuencia y duración estimada; todos obligatorios.
- Categorías: Alimentación, Actividad Física, Descanso, Hábitos de estudio.
- Frecuencia: diaria o semanal (CU04, HU-04). El ERS no define otros valores.
- Nombre único por cuenta: "Ya tienes un hábito con ese nombre." (HU-04 CA3, HU-05 CA6).
- Éxito: "Hábito creado exitosamente."; el hábito aparece de inmediato en activos.
- Listar: nombre, categoría y estado del día (pendiente/cumplido); si no hay hábitos, se
  invita a crear el primero (CU08 FA01).
- Cumplimiento: un registro por hábito y fecha; se puede desmarcar (CU05 FA01, HU-07 CA2).
  Fecha automática; los días sin registro cuentan como "No cumplido"; mensaje "Cumplimiento
  registrado."; error "No se pudo registrar el cumplimiento. Intenta de nuevo.".
- Editar: formulario precargado; todos los campos obligatorios; conserva historial;
  mensaje "Hábito actualizado correctamente.".
- Eliminar: confirmación "¿Estás seguro de que deseas eliminar este hábito? Esta acción no
  se puede deshacer."; éxito "Hábito eliminado correctamente."; cancelar no elimina.
- **Conflicto**: CU07 y HU-06 dicen eliminar físicamente historial y recordatorios; RF6/RF7
  exigen conservar registros y programación histórica sin recálculo retroactivo.

### Recordatorios y Notificaciones (RF13–RF16; CU13–CU16; HU-11–HU-14)

- Recordatorio por hábito: mensaje, hora `HH:MM` y días de la semana; todos obligatorios.
- Éxito: "Recordatorio configurado correctamente.".
- Permiso del navegador obligatorio; sin permiso se solicita antes de guardar (CU13 FA01).
- Activar/desactivar global y por hábito; el apagado global prevalece; no elimina el
  recordatorio; persiste entre sesiones (CU15, HU-13).
- Límite diario por defecto 5; se reinicia a medianoche en America/Bogota; al alcanzarlo se
  omite el envío y se registra el intento en logs (CU14 FA01, CU16).
- Push: incluye el nombre del hábito; solo con permiso; si el navegador bloquea, se registra
  en logs; si el servicio falla, se informa al guardar (CU14, HU-12).
- Al eliminar un hábito se eliminan sus recordatorios (HU-11 CA6, HU-06 CA3).

### Contenidos Educativos (RF17–RF21; CU17–CU20 + CU36; HU-15–HU-19)

- Listado en tarjetas: título, vista previa de `cuerpo`, `categoria_nombre` y `fuente` (OMS,
  MinSalud u otra reconocida); no se almacena `resumen`.
- Filtro por `categoria_id`; búsqueda por palabra clave; paginación; orden por `publicado_en`
  descendente; solo activos y visibles (HU-15 CA1–CA10, HU-16 CA1–CA10).
- Tarjeta con vista previa y botón "Leer más"; detalle con texto completo (máx. 1000
  caracteres), categoría y fuente.
- Mensajes: sin contenidos en categoría "No hay contenidos disponibles en esta categoría por
  el momento."; sin coincidencias de búsqueda, mensaje informativo.
- Contenido inactivo/oculto no visible ni accesible por identificador (404).
- Carga <3 s en red móvil; acciones de favorito/visto <2 s.
- Motivacional: se muestra en el panel principal; gestionado por administrador; se adapta al
  modo académico cuando aplique (módulo 007 fuera de alcance, se deja punto de extensión).
- Favoritos (RF19, Ideal): marcar/desmarcar idempotente, aislado por estudiante, sección
  dedicada, persistente, estado visual.
- Vistos (RF21, Ideal): marcar/desmarcar idempotente, persistente, indicador visual; no
  oculta el contenido ni elimina el favorito.

## Decisiones técnicas

| ID | Decisión | Justificación |
|----|----------|---------------|
| D1 | Monolito modular Spring Boot + SPA React | Manual Técnico y constitución |
| D2 | JWT de acceso 30 min + refresh token rotativo revocable | RNF7 y CU02 |
| D3 | Logout por inactividad de 30 min en cliente y expiración de servidor | RNF22, HU-02 CA6 |
| D4 | Correo normalizado en aplicación antes de persistir | RF1, HU-01 CA2 |
| D5 | Eliminación lógica de hábitos (`eliminado_en`) y conservación de registros | RF6/RF7 |
| D6 | Programación de hábitos append-only (`habito_programaciones`) | RF6/RF7, no recálculo |
| D7 | Frecuencia `DIARIA` o `SEMANAL`; `dias_semana` obligatorio en semanal | CU04, HU-04 |
| D8 | Un registro por hábito+fecha con upsert y toggle | RF5, CU05, HU-07 |
| D9 | Límite diario configurable 1–10, default 5 | RF16/HU-14 (ver A-4) |
| D10 | Web Push real con VAPID, service worker y scheduler de un minuto | RF14 es Esencial |
| D11 | Bitácora `notificaciones_enviadas` con estado y motivo | CU14 FA01, RNF20 |
| D12 | Microcontenidos en MongoDB con índices por `categoria_id`, estado y `publicado_en` | Manual Técnico |
| D13 | Endpoints de contenido de solo lectura para estudiantes | RF17/RF18/RF20; admin RF24–RF28 |
| D14 | Búsqueda, paginación y orden en servidor | HU-15/HU-16 |
| D15 | Favoritos y vistos en `contenido_visto` con PK (usuario, contenido) | RF19/RF21 Ideal, idempotencia |
| D16 | Contenido motivacional determinista por fecha Bogotá y fallback local (`tipo=frase`) | CU20 FA01 |
| D17 | Errores `{code,message,details}` y mensajes exactos de Notion | RNF6, CU/HU |
| D18 | Fechas y reinicio de límite en America/Bogota | Restricciones ERS |
| D19 | Correo de recuperación por SMTP configurable; en dev se registra en log | RF3 |

## Conflictos y aclaraciones

| ID | Conflicto | Tratamiento en este plan |
|----|-----------|--------------------------|
| A-1 | CU07/HU-06 eliminan historial; RF6/RF7 lo conservan | Prevalece ERS: soft delete; se desactivan/eliminan recordatorios; historial intacto |
| A-2 | El plan maestro difiere el envío push; RF14 es Esencial | Este plan incluye envío real con VAPID |
| A-3 | HU-11 CA4 "máx. 5 notificaciones activas/día" vs RF16/HU-14/CU16 "máx. enviadas/día configurable" | Se implementa el tope de **enviadas/día**; no hay tope de recordatorios activos |
| A-4 | HU-14 rango 1–10; ERS RF16 máximo 5; CU16 solo invalida <1 | Se adopta 1–10 con default 5; RF16 "máximo 5" se interpreta como default |
| A-5 | HU-03 revela si el correo existe; el spec previo no lo revelaba | Prevalece HU-03/CU03: mensaje "No encontramos una cuenta con ese correo" |
| A-6 | RNF7 exige refresh token; duración no especificada | 7 días deslizantes, revocable, configurable |
| A-7 | Notion duplica numeración: dos "HU-13", dos "HU-26"; HU-15 cita CU#12; HU-19 cita CU#13 | Se usa el ID de página como clave y la matriz de trazabilidad canónica |
| A-8 | RF19 es Ideal; el MVP previo lo excluía | Se planifica como fase opcional F6, no bloquea el MVP |
| A-9 | RF21 no existía en la ERS previa | Se incorporó como Ideal y se planifica como fase opcional F7 |
| A-10 | RF13 no limita recordatorios por hábito | Se permiten varios; la UI ofrece uno por hábito por simplicidad |

## Alternativas descartadas

- **Eliminación física de hábitos**: incumple RF6/RF7 y rompe RF12/HU-10.
- **Solo registrar suscripciones sin enviar push**: incumple RF14 Esencial.
- **Filtrado y búsqueda en cliente**: incumple paginación y rendimiento de HU-15/HU-16.
- **Guardar favoritos o vistos en MongoDB dentro del documento de contenido**: rompe el
  aislamiento por estudiante y la idempotencia simple.
- **Microservicios**: costo operativo sin beneficio para el equipo y alcance.
