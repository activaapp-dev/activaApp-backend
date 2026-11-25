# API Contracts: Módulos Usuario, Hábitos, Recordatorios y Contenidos

Base URL: `/api/v1` · Auth: `Authorization: Bearer <access_token>` · Errores:
`{"code":"...","message":"...","details":[...]}`

## Convenciones

| Código | Uso |
|--------|-----|
| 200 | consulta/actualización |
| 201 | creación |
| 202 | recuperación solicitada |
| 204 | logout, eliminación |
| 400 | validación de negocio |
| 401 | no autenticado / credenciales inválidas / token vencido |
| 403 | rol insuficiente |
| 404 | inexistente o de otro usuario |
| 409 | duplicado (correo, nombre de hábito) |
| 429 | cuenta bloqueada o límite de notificaciones |
| 503 | MongoDB/servicio externo no disponible |

Los mensajes de usuario son los textos exactos de Notion. `code` es estable para pruebas.

## Autenticación (RF1–RF3, CU01–CU03, HU-01–HU-03)

### POST `/auth/register` (público)

```json
{"nombre_completo":"Ana Pérez","email":" Ana@Correo.com ","password":"Secreta123","confirmacion":"Secreta123"}
```

`201` → `{id,nombre_completo,email,rol,access_token,refresh_token,expires_in:1800}`
(sesión iniciada automáticamente).

| Caso | Código | code | message |
|------|--------|------|---------|
| Campo vacío | 400 | `CAMPO_OBLIGATORIO` | "Este campo es obligatorio." |
| Correo inválido o >254 | 400 | `EMAIL_INVALIDO` | "Ingresa un correo electrónico válido." |
| Contraseña débil | 400 | `PASSWORD_DEBIL` | "La contraseña debe tener al menos 8 caracteres e incluir al menos 3 de las 4 categorías: mayúsculas, minúsculas, números y caracteres especiales." |
| Confirmación distinta | 400 | `PASSWORD_NO_COINCIDE` | "Las contraseñas no coinciden" |
| Correo existente | 409 | `EMAIL_YA_EXISTE` | "Este correo ya tiene una cuenta registrada." |
| Error interno | 500 | `REGISTRO_FALLIDO` | "No pudimos completar el registro. Intenta nuevamente." |

Idempotencia: dos envíos simultáneos producen una cuenta y una sesión; el segundo recibe
`409` o la misma cuenta, sin duplicar.

### POST `/auth/login` (público)

```json
{"email":"ana@correo.com","password":"Secreta123"}
```

`200` → `{id,nombre_completo,email,rol,access_token,refresh_token,expires_in:1800}`.

| Caso | Código | code | message |
|------|--------|------|---------|
| Campos vacíos | 400 | `CAMPOS_REQUERIDOS` | "Complete todos los campos." |
| Correo inválido | 400 | `EMAIL_INVALIDO` | "Ingrese un correo electrónico válido." |
| Credenciales | 401 | `CREDENCIALES_INVALIDAS` | "Usuario o contraseña inválidos." |
| 5 fallos | 429 | `CUENTA_BLOQUEADA` | "Demasiados intentos fallidos. Intente de nuevo en 15 minutos." |
| Servicio caído | 503 | `AUTH_NO_DISPONIBLE` | "No se pudo conectar con el servidor. Intente de nuevo más tarde." |

`429` incluye `bloqueado_hasta` (ISO-8601 con offset Bogotá).

### POST `/auth/refresh`

```json
{"refresh_token":"..."}
```

`200` → nuevo par `{access_token,refresh_token,expires_in:1800}`; rota y revoca el anterior.
`401 TOKEN_INVALIDO` si expiró, fue revocado o no existe.

### POST `/auth/logout`

`204`. Revoca el refresh token presentado. El access token expira en ≤30 min.

### POST `/auth/forgot-password` (público)

```json
{"email":"ana@correo.com"}
```

| Caso | Código | message |
|------|--------|---------|
| Correo existe | 202 | "Te enviamos un enlace a tu correo para restablecer tu contraseña." |
| Correo no existe | 404 | "No encontramos una cuenta con ese correo" |
| Correo inválido | 400 | "Ingresa un correo electrónico válido." |

El enlace contiene un token de un solo uso con vigencia de 30 minutos. En desarrollo se
registra en log si `APP_RESET_EXPOSE_TOKEN=true`; en producción se envía por SMTP.

### POST `/auth/reset-password` (público)

```json
{"token":"...","password":"NuevaClave123","confirmacion":"NuevaClave123"}
```

`204` → éxito; el frontend muestra "Contraseña actualizada correctamente." y redirige al
login. `400 TOKEN_EXPIRADO` "Este enlace ha expirado. Solicita uno nuevo."; `400` de
contraseña con los mismos mensajes del registro.

### GET `/usuarios/me`

`200` → `{id,nombre_completo,email,rol,estado}`.

## Hábitos (RF4–RF8, CU04–CU08, HU-04–HU-07)

### GET `/habitos`

`200` → `[{id,nombre,categoria,frecuencia,dias_semana,duracion_dias,activo,cumplido_hoy}]`.
Solo activos y no eliminados del usuario autenticado. Si la lista está vacía, responde
`200 []` y el frontend muestra "Aún no tienes hábitos registrados. ¡Crea tu primer hábito
para ver tu progreso!" (CP8); la API no añade un campo `mensaje`.

### POST `/habitos`

```json
{"nombre":"Caminar 20 min","categoria":"ACTIVIDAD_FISICA","frecuencia":"SEMANAL","dias_semana":"1,3,5","duracion_dias":30}
```

`201` → hábito creado; mensaje "Hábito creado exitosamente.".

| Caso | Código | code | message |
|------|--------|------|---------|
| Campo faltante | 400 | `CAMPO_OBLIGATORIO` | mensaje indicando el campo requerido |
| Nombre duplicado | 409 | `HABITO_DUPLICADO` | "Ya tienes un hábito con ese nombre." |
| Frecuencia/días inválidos | 400 | `FRECUENCIA_INVALIDA` | mensaje de validación |

Categorías: `ALIMENTACION`, `ACTIVIDAD_FISICA`, `DESCANSO`, `ESTUDIO`.
Frecuencias: `DIARIA` (`dias_semana` vacío) o `SEMANAL` (CSV ISO 1–7 ordenado y sin
duplicados). `DIARIA` con días o `SEMANAL` sin días/duplicados/desorden → `400`.
El nombre se normaliza con `lower(trim(nombre))` y conserva espacios internos.

### PUT `/habitos/{id}`

Mismos campos que creación. `200` → "Hábito actualizado correctamente.". Conserva
`registros_habito` y cierra/crea `habito_programaciones` sin tocar el pasado. `404` si no
es del usuario; `409 HABITO_DUPLICADO` si el nuevo nombre coincide con otro.

### DELETE `/habitos/{id}`

`204` sin cuerpo; el frontend muestra "Hábito eliminado correctamente." tras la respuesta.
Soft delete (`eliminado_en`, `activo=false`); conserva registros y programación (A-1);
desactiva recordatorios asociados. El frontend confirma con "¿Estás seguro de que deseas
eliminar este hábito? Esta acción no se puede deshacer.".

### PUT `/habitos/{id}/registros/{fecha}`

```json
{"cumplido":true}
```

`200` → `{habito_id,fecha,cumplido}`; mensaje "Cumplimiento registrado.".
Upsert único por hábito+fecha; `cumplido=false` desmarca (CU05 FA01). El front envía hoy en
Bogotá por defecto y puede hacer backdating dentro de `[hoy.minusMonths(6), hoy]`. Fuera de
rango → `400 FECHA_FUERA_RANGO`; `404` si el hábito es ajeno o está eliminado.
Error de conexión en frontend: "No se pudo registrar el cumplimiento. Intenta de nuevo.".

### GET `/habitos/{id}/registros?desde=...&hasta=...`

`200` → `[{fecha,cumplido}]`; máximo 6 meses. Sin registros, `200 []`; permite consultar el
historial de un hábito propio eliminado. El frontend muestra los días sin registro como
"No cumplido" para estadísticas.

## Recordatorios y Notificaciones (RF13–RF16, CU13–CU16, HU-11–HU-14)

### GET `/recordatorios?habito_id={opcional}`

`200` → `[{id,habito_id,mensaje,hora,dias_semana,activo}]`.

### POST `/recordatorios`

```json
{"habito_id":1,"mensaje":"Hora de caminar","hora":"20:30","dias_semana":"1,2,3,4,5","activo":true}
```

`201` → recordatorio; mensaje "Recordatorio configurado correctamente.".
Validaciones: hábito propio y activo; mensaje obligatorio; hora `HH:MM`; días ISO no vacíos;
`400` con mensaje del campo. Si el navegador no tiene permiso, el frontend lo solicita antes
de guardar (CU13 FA01). Si el servicio push no está disponible, `503` y no se guarda.

### PUT `/recordatorios/{id}` · DELETE `/recordatorios/{id}`

`200` actualizado · `204` eliminado. `404` si no es del usuario. Eliminar el recordatorio no
elimina el hábito.

### PATCH `/recordatorios/{id}/estado`

```json
{"activo":false}
```

`200`. Desactivar no elimina; puede reactivarse (HU-11 CA5, HU-13 CA4).

### GET `/recordatorios/preferencias`

`200` → `{notificaciones_activas:true,limite_diario:5}` (defaults si no existe).

### PUT `/recordatorios/preferencias`

```json
{"notificaciones_activas":true,"limite_diario":5}
```

`200`. `limite_diario` entero 1–5 (A-4); fuera de rango `400 LIMITE_INVALIDO` y se mantiene
el valor anterior. El cambio aplica de inmediato; el conteo se reinicia a las 00:00 Bogotá.
Si `notificaciones_activas=false`, no se envía ninguna notificación, aunque el hábito esté
activo (HU-13 CA3).

### POST `/recordatorios/suscripciones`

```json
{"endpoint":"https://...","p256dh":"...","auth":"..."}
```

`201` → `{id}`. Idempotente por `endpoint`; varias suscripciones por usuario permitidas.
`400` si faltan claves. Las claves no se registran en logs.

### DELETE `/recordatorios/suscripciones/{id}`

`204`. Solo el dueño; `404` si no existe.

### GET `/recordatorios/historial?desde=...&hasta=...`

`200` → `[{id,tipo,estado,motivo,enviada_en}]` sin PII ni claves. Máximo 6 meses.

### Comportamiento del envío (CU14, HU-12)

1. Scheduler cada minuto busca recordatorios activos cuya hora y día coincidan en Bogotá.
2. Omite si: preferencia global off, hábito eliminado/inactivo, recordatorio inactivo, sin
   suscripción activa, o límite diario alcanzado. Registra `OMITIDA` con `motivo`.
3. Envía Web Push con el nombre del hábito en el cuerpo.
4. Registra `ENVIADA` o `ERROR`; un 404/410 desactiva la suscripción.
5. Nunca supera `limite_diario` notificaciones `ENVIADA` por fecha Bogotá.

## Contenidos Educativos (RF17–RF21, CU17–CU20 + CU36, HU-15–HU-19)

### GET `/contenidos?categoria_id=&q=&page=0&size=20`

`200` → `{items:[{id,titulo,cuerpo,tipo,categoria_id,categoria_nombre,fuente,publicado_en}],page,size,total,total_pages}`.
Solo `activo=true` y `visible_estudiantes=true`; orden `publicado_en` descendente; búsqueda
case-insensitive en título y cuerpo; paginación con `size` máximo 50. `categoria_id` inválido
→ `400`; sin resultados → lista vacía y mensaje informativo en frontend. No se devuelve
`resumen`; el frontend calcula la vista previa desde `cuerpo`.

### GET `/contenidos/{id}`

`200` → `{id,titulo,cuerpo,tipo,categoria_id,categoria_nombre,fuente,publicado_en,tags,url_media}`.
`404` si no existe, está inactivo u oculto (HU-15 CA8). Si no hay fuente en `tip`/`rutina`, se
muestra una nota (CU18 FA01); la publicación sin fuente se rechaza en administración (RF18).

### GET `/contenidos/motivacional`

`200` → `{id,titulo,cuerpo,fuente}` del contenido `tipo=frase` activo y visible,
seleccionado de forma determinista por fecha Bogotá. Si no hay, `200` con mensaje
predeterminado local (CU20 FA01); si Mongo falla, el frontend usa el fallback sin bloquear
la pantalla.

### Favoritos (RF19, Ideal — fase opcional F6)

- `PUT /contenidos/{id}/favorito` → `204`; idempotente.
- `DELETE /contenidos/{id}/favorito` → `204`; idempotente, no falla si no existía.
- `GET /contenidos/favoritos?page=&size=` → mismos campos del listado.
- Aislado por usuario; `404` si el contenido no está activo/visible.

### Vistos (RF21, Ideal — fase opcional F7)

- `PUT /contenidos/{id}/visto` → `204`; idempotente; crea/actualiza `visto_en`.
- `DELETE /contenidos/{id}/visto` → `204`; idempotente; no elimina el favorito.
- `GET /contenidos/vistos?page=&size=` → mismos campos del listado.
- Aislado por usuario; `404` si el contenido no está activo/visible; no oculta el contenido.

### Administración (RF24–RF28, fuera de alcance)

Las rutas `/admin/contenidos` existen en el contrato del plan maestro, pero este plan no las
implementa. Cualquier intento de un estudiante devuelve `403`; el seeding de microcontenidos
se hace por script.

## Matriz de trazabilidad

| RF | CU | HU | Endpoints | Entidades |
|----|----|----|-----------|-----------|
| RF1 | CU01 | HU-01 | POST /auth/register | usuarios, refresh_tokens |
| RF2 | CU02 | HU-02 | POST /auth/login, /auth/refresh, /auth/logout | usuarios, refresh_tokens |
| RF3 | CU03 | HU-03 | POST /auth/forgot-password, /auth/reset-password | password_reset_tokens |
| RF4 | CU04 | HU-04 | POST /habitos | habitos, habito_programaciones |
| RF5 | CU05 | HU-07 | PUT /habitos/{id}/registros/{fecha} | registros_habito |
| RF6 | CU06 | HU-05 | PUT /habitos/{id} | habitos, habito_programaciones |
| RF7 | CU07 | HU-06 | DELETE /habitos/{id} | habitos, registros_habito |
| RF8 | CU08 | — | GET /habitos | habitos, registros_habito |
| RF13 | CU13 | HU-11 | POST/PUT/DELETE /recordatorios | recordatorios |
| RF14 | CU14 | HU-12 | scheduler + suscripciones | recordatorios, notificaciones_enviadas, push_subscriptions |
| RF15 | CU15 | HU-13 | PATCH /recordatorios/{id}/estado, PUT /preferencias | recordatorios, preferencias_notificacion |
| RF16 | CU16 | HU-14 | GET/PUT /recordatorios/preferencias | preferencias_notificacion, notificaciones_enviadas |
| RF17 | CU17 | HU-15 | GET /contenidos, GET /contenidos/{id} | microcontenidos |
| RF18 | CU18 | HU-16 | GET /contenidos/{id} | microcontenidos |
| RF19 | CU19 | HU-17 | /contenidos/favoritos, /contenidos/{id}/favorito | contenido_visto, microcontenidos |
| RF20 | CU20 | HU-18 (página titulada HU-26) | GET /contenidos/motivacional | microcontenidos |
| RF21 | CU36 | HU-19 | /contenidos/vistos, /contenidos/{id}/visto | contenido_visto, microcontenidos |
