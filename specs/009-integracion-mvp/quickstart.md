# Quickstart: validación de los cuatro módulos

**Alcance**: Usuario, Hábitos, Recordatorios y Contenidos; favoritos (RF19) y vistos (RF21)
opcionales. No incluye seguimiento, académico, racha, administración de contenidos ni IA.

## Prerrequisitos

- JDK 17 y Maven; Node 20+ (cuando se cree `frontend/`).
- MySQL 8 y MongoDB 7 locales o vía `infra/docker-compose.yml`.
- Variables de `.env.example`: `SPRING_DATASOURCE_*`, `SPRING_DATA_MONGODB_URI`,
  `JWT_SECRET`, `APP_CORS_ORIGINS`; `VAPID_*` y `SMTP_*` se incorporan en F3.
- Migraciones Flyway aplicadas al arrancar; seed de microcontenidos con el script de dev.

## Arranque

```bash
# backend (Maven debe usar JDK 17)
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
mvn -f backend/pom.xml spring-boot:run

# frontend (pendiente de scaffolding)
npm --prefix frontend install
npm --prefix frontend run dev
```

API en `http://localhost:8080/api/v1`; Swagger en `/swagger-ui.html`.

## Escenarios de validación

### 1. Registro (RF1 / CU01 / HU-01)

1. Registrar con nombre, correo nuevo y contraseña `Secreta123`, confirmación igual.
   → 201, sesión iniciada, redirección al panel con el nombre.
2. Repetir con el mismo correo en mayúsculas/espacios.
   → 409 "Este correo ya tiene una cuenta registrada.".
3. Contraseña `abc` → 400 con el mensaje de complejidad.
4. Confirmación distinta → 400 "Las contraseñas no coinciden".
5. Enviar dos veces seguidas → una sola cuenta y una sola sesión.
6. Campo vacío → "Este campo es obligatorio.".

### 2. Login y sesión (RF2 / CU02 / HU-02)

1. Credenciales válidas → 200 y panel con nombre.
2. Correo inexistente o clave errada → 401 "Usuario o contraseña inválidos.".
3. Campos vacíos → 400 "Complete todos los campos.".
4. Cinco fallos consecutivos → 429 "Demasiados intentos fallidos. Intente de nuevo en 15
   minutos."; esperar 15 min o reiniciar con éxito.
5. Dejar la sesión inactiva 30 min → cierre automático.
6. `POST /auth/refresh` con el refresh vigente → nuevo par; el anterior queda revocado.

### 3. Recuperación (RF3 / CU03 / HU-03)

1. "¿Olvidaste tu contraseña?" visible en login.
2. Correo registrado → 202 y mensaje "Te enviamos un enlace a tu correo para restablecer tu
   contraseña."; el enlace llega (o se registra en dev).
3. Correo no registrado → 404 "No encontramos una cuenta con ese correo".
4. Usar el enlace antes de 30 min → cambio exitoso y mensaje "Contraseña actualizada
   correctamente."; el token no se reutiliza.
5. Usar el enlace después de 30 min → "Este enlace ha expirado. Solicita uno nuevo.".

### 4. Hábitos (RF4–RF8 / CU04–CU08 / HU-04–HU-07)

1. Crear hábito con nombre, categoría, frecuencia y duración → aparece en activos y mensaje
   "Hábito creado exitosamente.".
2. Crear otro con el mismo nombre → 409 "Ya tienes un hábito con ese nombre.".
3. Listar → nombre, categoría y estado del día; sin hábitos, invitación a crear el primero.
4. Marcar cumplido → "Cumplimiento registrado."; volver a pulsar desmarca (un registro por
   día). Los días sin registro cuentan como no cumplido.
5. Editar nombre/categoría/frecuencia → "Hábito actualizado correctamente."; el historial
   sigue intacto.
6. Eliminar → confirmación exacta, luego "Hábito eliminado correctamente."; el hábito
   desaparece de activos, pero sus registros históricos permanecen en base de datos.
7. Cancelar la confirmación → el hábito sigue en la lista.

### 5. Recordatorios (RF13–RF16 / CU13–CU16 / HU-11–HU-14)

1. Configurar mensaje, hora `20:30` y días 1–5 → "Recordatorio configurado correctamente.".
2. Sin permiso del navegador → se solicita antes de guardar.
3. Desactivar el recordatorio → no se envía, pero no se elimina; reactivar lo restaura.
4. Desactivar notificaciones globalmente → no se envía ninguna, aunque el hábito esté activo.
5. Límite diario 5 (default) → la sexta notificación del día se omite y se registra como
   `OMITIDA/LIMITE`; el contador se reinicia a las 00:00 Bogotá.
6. Guardar límite 0 o 6 → 400 y se conserva el valor anterior.
7. Eliminar un hábito → sus recordatorios quedan inactivos.
8. Notificación push → incluye el nombre del hábito; con permiso bloqueado se registra
   `OMITIDA/SIN_PERMISO`.

### 6. Contenidos (RF17–RF21 / CU17–CU20 + CU36 / HU-15–HU-19)

1. Abrir contenidos → tarjetas con título, vista previa de `cuerpo`, categoría y fuente.
2. Filtrar por Alimentación → solo ese `categoria_id`; sin resultados, "No hay contenidos
   disponibles en esta categoría por el momento.".
3. Buscar por palabra clave → coincidencias; sin coincidencias, mensaje informativo.
4. Cuerpo extenso → botón "Leer más"; detalle con texto completo y fuente; sin `resumen`.
5. Abrir por ID un contenido inactivo/oculto → 404.
6. Paginación y orden → más recientes por `publicado_en`; `page/size` respetados.
7. Panel principal → contenido motivacional del día (`tipo=frase`); sin contenido, mensaje
   predeterminado.
8. (Opcional RF19) Marcar favorito dos veces → sin duplicado; desmarcar → desaparece de la
   sección; otro estudiante no ve esos favoritos.
9. (Opcional RF21) Marcar visto dos veces → sin duplicado; indicador persistente; el
   contenido sigue visible y desmarcar visto no elimina el favorito.

## Pruebas automatizadas

```bash
mvn -f backend/pom.xml test          # JUnit 5 + MockMvc
npm --prefix frontend test           # Vitest + RTL (cuando exista frontend)
```

Cobertura mínima: registro/login/bloqueo/refresh, CRUD de hábitos con historial,
límite diario y omisiones de push, filtros/búsqueda/paginación y visibilidad de contenidos.

## Criterios de aceptación globales

- Mensajes exactos de Notion en todos los casos anteriores.
- 100% de RF1–RF8 y RF13–RF21 cubiertos por al menos una prueba.
- RF19 cubierto solo si se ejecuta la fase opcional F6; RF21 solo si se ejecuta F7.
- Ningún log contiene contraseñas, tokens, claves push ni datos personales.
