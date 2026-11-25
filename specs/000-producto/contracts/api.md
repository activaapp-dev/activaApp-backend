# API Contracts: ActivaApp MVP

Base URL: `/api/v1` Â· Auth: `Authorization: Bearer <JWT>` Â· Errores: `{code, message}`

## Convenciones

| CÃ³digo | Uso |

`201`:

```json
{
  "mensaje": "Hábito creado exitosamente.",
  "habito": {
    "id": 1,
    "nombre": "Caminar 20 min",
    "categoria": "ACTIVIDAD_FISICA",
    "frecuencia": "DIARIA",
    "dias_semana": "",
    "duracion_dias": 30,
    "activo": true,
    "cumplido_hoy": false
  }
}
```
| 200 | consulta/actualizaciÃ³n exitosa |
| 201 | recurso creado |
| 202 | aceptado (recuperaciÃ³n de contraseÃ±a) |
| 204 | eliminaciÃ³n exitosa |
| 400 | validaciÃ³n de negocio |
| 401 | no autenticado / credenciales invÃ¡lidas |
| 403 | rol insuficiente |
| 404 | recurso inexistente o de otro usuario |
| 409 | conflicto (correo duplicado, registro duplicado) |
| 429 | lÃ­mite de intentos o notificaciones |
| 503 | MongoDB no disponible |

## AutenticaciÃ³n (RF1â€“RF3)

### POST `/auth/register` (pÃºblico)

```json
{"nombre_completo":"Ana PÃ©rez","email":"ana@correo.com","password":"Secreta123","confirmacion":"Secreta123"}
```

`201` â†’ `{id, nombre_completo, email, rol, token}` Â· `409 EMAIL_YA_EXISTE`

### POST `/auth/login` (pÃºblico)

```json
{"email":"ana@correo.com","password":"Secreta123"}
```

`200` â†’ `{id, nombre_completo, email, rol, token}` Â· `401 INVALID_CREDENTIALS`
`429 CUENTA_BLOQUEADA` con `bloqueado_hasta`.

### POST `/auth/forgot-password` (pÃºblico)

```json
{"email":"ana@correo.com"}
```

`202` â†’ `{"message":"Si el correo estÃ¡ registrado, recibirÃ¡s un enlace de recuperaciÃ³n."}`
En dev, si `APP_RESET_EXPOSE_TOKEN=true`, incluye `dev_token`.

### POST `/auth/reset-password` (pÃºblico)

```json
{"token":"...","password":"NuevaClave123","confirmacion":"NuevaClave123"}
```

`204` Â· `400 TOKEN_INVALIDO`

## Usuario autenticado

### GET `/usuarios/me`

`200` â†’ `{id, nombre_completo, email, rol, estado}`

## HÃ¡bitos (RF4â€“RF8)

### GET `/habitos`

`200` â†’ `[{id, nombre, categoria, frecuencia, dias_semana, duracion_dias, activo, cumplido_hoy}]`

### POST `/habitos`

```json
{"nombre":"Caminar 20 min","categoria":"ACTIVIDAD_FISICA","frecuencia":"DIARIA","dias_semana":"","duracion_dias":30}
```

`201`:

```json
{
  "mensaje": "Hábito creado exitosamente.",
  "habito": {
    "id": 1,
    "nombre": "Caminar 20 min",
    "categoria": "ACTIVIDAD_FISICA",
    "frecuencia": "DIARIA",
    "dias_semana": "",
    "duracion_dias": 30,
    "activo": true,
    "cumplido_hoy": false
  }
}
```
### PUT `/habitos/{id}` Â· DELETE `/habitos/{id}`

`200` actualizado Â· `204` eliminado sin cuerpo (soft delete); el front muestra
"HÃ¡bito eliminado correctamente.". Solo el dueÃ±o; `404` si no existe.

### PUT `/habitos/{id}/registros/{fecha}`

```json
{"cumplido":true}
```

`200` â†’ `{habito_id, fecha, cumplido}` (idempotente por hÃ¡bito+fecha). La fecha va en la
ruta; el front envÃ­a hoy en BogotÃ¡ por defecto y admite backdating dentro de
`[hoy.minusMonths(6), hoy]`. Fuera de rango â†’ `400`; hÃ¡bito ajeno o eliminado â†’ `404`.

### GET `/habitos/{id}/registros?desde=2026-05-11&hasta=2026-11-11`

`200` â†’ `[{fecha, cumplido}]` (mÃ¡ximo 6 meses; permite hÃ¡bito propio eliminado).

## Seguimiento (RF9â€“RF12)

### GET `/seguimiento/semana`

`200` â†’ `{desde, hasta, porcentaje_general, por_habito:[{habito_id,nombre,cumplidos,esperados,porcentaje}]}`

### GET `/seguimiento/historial?habito_id={opcional}`

`200` â†’ `{desde, hasta, dias:[{fecha,cumplido}]}`. Rango desde la fecha de registro si la
cuenta tiene menos de 6 meses.

## Recordatorios (RF13â€“RF16)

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

`201` â†’ suscripciÃ³n registrada.

### GET `/recordatorios/historial`

`200` â†’ Ãºltimas notificaciones enviadas (sin PII).

## Contenidos (RF17â€“RF21)

### GET `/contenidos?categoria_id=alimentacion&q=&page=0&size=20`

`200` â†’ `{items:[{id,titulo,cuerpo,tipo,categoria_id,categoria_nombre,fuente,publicado_en}],page,size,total,total_pages}`
(solo activos y visibles; orden `publicado_en` desc; `size` mÃ¡ximo 50).

### GET `/contenidos/{id}`

`200` â†’ `{id,titulo,cuerpo,tipo,categoria_id,categoria_nombre,fuente,publicado_en,tags,url_media}`;
`404` si no existe, estÃ¡ inactivo u oculto.

### GET `/contenidos/motivacional`

`200` â†’ frase (`tipo=frase`) activa/visible del dÃ­a; fallback local si no hay o Mongo cae.

### Favoritos (RF19, opcional)

- `PUT/DELETE /contenidos/{id}/favorito` â†’ `204`, idempotente.
- `GET /contenidos/favoritos?page=&size=` â†’ mismo formato del listado.

### Vistos (RF21, opcional)

- `PUT/DELETE /contenidos/{id}/visto` â†’ `204`, idempotente; no oculta el contenido.
- `GET /contenidos/vistos?page=&size=` â†’ mismo formato del listado.

## AdministraciÃ³n (RF24â€“RF28) â€” `ROLE_ADMINISTRADOR`

### GET `/admin/contenidos` Â· POST `/admin/contenidos`

```json
{"titulo":"HidrataciÃ³n","cuerpo":"...","tipo":"tip","categoria_id":"alimentacion","fuente":"OMS","visible_estudiantes":true,"activo":true}
```

### PUT `/admin/contenidos/{id}` Â· DELETE `/admin/contenidos/{id}`

`403` para estudiantes (RF28).

## Contexto acadÃ©mico (RF29â€“RF32)

### GET/POST `/academico/periodos`

```json
{"titulo":"Parciales","tipo":"EVALUACION","fecha_inicio":"2026-11-10","fecha_fin":"2026-11-20"}
```

### PUT/DELETE `/academico/periodos/{id}`

### GET `/academico/modo`

`200` â†’ `{modo:"ALERTA", desde, hasta, proximo_cambio, mensaje, habitos_minimos}`

## Racha (RF33â€“RF36)

### GET `/racha`

`200` â†’ `{dias_consecutivos, record_historico, ultima_fecha_cumplimiento, protegida_hasta, en_riesgo, mensaje}`

### POST `/racha/proteger`

```json
{"hasta":"2026-11-20"}
```

`200` â†’ racha protegida hasta la fecha (normalmente derivada del calendario acadÃ©mico).
