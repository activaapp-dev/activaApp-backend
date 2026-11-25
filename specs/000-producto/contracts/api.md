# API Contracts: ActivaApp MVP

Base URL: `/api/v1` · Auth: `Authorization: Bearer <JWT>` · Errores: `{code, message}`

## Convenciones

| Código | Uso |
|--------|-----|
| 200 | consulta/actualización exitosa |
| 201 | recurso creado |
| 202 | aceptado (recuperación de contraseña) |
| 204 | eliminación exitosa |
| 400 | validación de negocio |
| 401 | no autenticado / credenciales inválidas |
| 403 | rol insuficiente |
| 404 | recurso inexistente o de otro usuario |
| 409 | conflicto (correo duplicado, registro duplicado) |
| 429 | límite de intentos o notificaciones |
| 503 | MongoDB no disponible |

## Autenticación (RF1–RF3)

### POST `/auth/register` (público)

```json
{"nombre_completo":"Ana Pérez","email":"ana@correo.com","password":"Secreta123","confirmacion":"Secreta123"}
```

`201` → `{id, nombre_completo, email, rol, token}` · `409 EMAIL_YA_EXISTE`

### POST `/auth/login` (público)

```json
{"email":"ana@correo.com","password":"Secreta123"}
```

`200` → `{id, nombre_completo, email, rol, token}` · `401 INVALID_CREDENTIALS`
`429 CUENTA_BLOQUEADA` con `bloqueado_hasta`.

### POST `/auth/forgot-password` (público)

```json
{"email":"ana@correo.com"}
```

`202` → `{"message":"Si el correo está registrado, recibirás un enlace de recuperación."}`
En dev, si `APP_RESET_EXPOSE_TOKEN=true`, incluye `dev_token`.

### POST `/auth/reset-password` (público)

```json
{"token":"...","password":"NuevaClave123","confirmacion":"NuevaClave123"}
```

`204` · `400 TOKEN_INVALIDO`

## Usuario autenticado

### GET `/usuarios/me`

`200` → `{id, nombre_completo, email, rol, estado}`

## Hábitos (RF4–RF8)

### GET `/habitos`

`200` → `[{id, nombre, categoria, frecuencia, dias_semana, duracion_dias, activo, cumplido_hoy}]`

### POST `/habitos`

```json
{"nombre":"Caminar 20 min","categoria":"ACTIVIDAD_FISICA","frecuencia":"DIARIA","dias_semana":"","duracion_dias":30}
```

`201` → hábito creado.

### PUT `/habitos/{id}` · DELETE `/habitos/{id}`

`200` actualizado · `204` eliminado sin cuerpo (soft delete); el front muestra
"Hábito eliminado correctamente.". Solo el dueño; `404` si no existe.

### PUT `/habitos/{id}/registros/{fecha}`

```json
{"cumplido":true}
```

`200` → `{habito_id, fecha, cumplido}` (idempotente por hábito+fecha). La fecha va en la
ruta; el front envía hoy en Bogotá por defecto y admite backdating dentro de
`[hoy.minusMonths(6), hoy]`. Fuera de rango → `400`; hábito ajeno o eliminado → `404`.

### GET `/habitos/{id}/registros?desde=2026-05-11&hasta=2026-11-11`

`200` → `[{fecha, cumplido}]` (máximo 6 meses; permite hábito propio eliminado).

## Seguimiento (RF9–RF12)

### GET `/seguimiento/semana`

`200` → `{desde, hasta, porcentaje_general, por_habito:[{habito_id,nombre,cumplidos,esperados,porcentaje}]}`

### GET `/seguimiento/historial?habito_id={opcional}`

`200` → `{desde, hasta, dias:[{fecha,cumplido}]}`. Rango desde la fecha de registro si la
cuenta tiene menos de 6 meses.

## Recordatorios (RF13–RF16)

### GET/POST `/recordatorios`

```json
{"habito_id":1,"hora":"20:30","dias_semana":"1,2,3,4,5","activo":true}
```

### PUT/DELETE `/recordatorios/{id}`

### GET/PUT `/recordatorios/preferencias`

```json
{"notificaciones_activas":true,"limite_diario":5}
```

### POST `/recordatorios/push-subscription`

```json
{"endpoint":"https://...","p256dh":"...","auth":"..."}
```

`201` → suscripción registrada.

### GET `/recordatorios/historial`

`200` → últimas notificaciones enviadas (sin PII).

## Contenidos (RF17–RF21)

### GET `/contenidos?categoria_id=alimentacion&q=&page=0&size=20`

`200` → `{items:[{id,titulo,cuerpo,tipo,categoria_id,categoria_nombre,fuente,publicado_en}],page,size,total,total_pages}`
(solo activos y visibles; orden `publicado_en` desc; `size` máximo 50).

### GET `/contenidos/{id}`

`200` → `{id,titulo,cuerpo,tipo,categoria_id,categoria_nombre,fuente,publicado_en,tags,url_media}`;
`404` si no existe, está inactivo u oculto.

### GET `/contenidos/motivacional`

`200` → frase (`tipo=frase`) activa/visible del día; fallback local si no hay o Mongo cae.

### Favoritos (RF19, opcional)

- `PUT/DELETE /contenidos/{id}/favorito` → `204`, idempotente.
- `GET /contenidos/favoritos?page=&size=` → mismo formato del listado.

### Vistos (RF21, opcional)

- `PUT/DELETE /contenidos/{id}/visto` → `204`, idempotente; no oculta el contenido.
- `GET /contenidos/vistos?page=&size=` → mismo formato del listado.

## Administración (RF24–RF28) — `ROLE_ADMINISTRADOR`

### GET `/admin/contenidos` · POST `/admin/contenidos`

```json
{"titulo":"Hidratación","cuerpo":"...","tipo":"tip","categoria_id":"alimentacion","fuente":"OMS","visible_estudiantes":true,"activo":true}
```

### PUT `/admin/contenidos/{id}` · DELETE `/admin/contenidos/{id}`

`403` para estudiantes (RF28).

## Contexto académico (RF29–RF32)

### GET/POST `/academico/periodos`

```json
{"titulo":"Parciales","tipo":"EVALUACION","fecha_inicio":"2026-11-10","fecha_fin":"2026-11-20"}
```

### PUT/DELETE `/academico/periodos/{id}`

### GET `/academico/modo`

`200` → `{modo:"ALERTA", desde, hasta, proximo_cambio, mensaje, habitos_minimos}`

## Racha (RF33–RF36)

### GET `/racha`

`200` → `{dias_consecutivos, record_historico, ultima_fecha_cumplimiento, protegida_hasta, en_riesgo, mensaje}`

### POST `/racha/proteger`

```json
{"hasta":"2026-11-20"}
```

`200` → racha protegida hasta la fecha (normalmente derivada del calendario académico).
