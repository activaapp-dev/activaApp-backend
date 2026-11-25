# Quickstart: ActivaApp MVP

## Requisitos

- Java 17 + Maven 3.9+
- Node.js 18+ (probado con 20/22) + npm 9+
- Docker (opcional, para MySQL/Mongo reales)

## 1. Variables de entorno

```bash
cp .env.example .env
# edita JWT_SECRET (>=32 caracteres) y credenciales de BD
```

## 2. Backend (H2 en memoria, sin Docker)

```bash
cd backend
mvn spring-boot:run
# http://localhost:8080
# Swagger: http://localhost:8080/swagger-ui.html
# H2 console: http://localhost:8080/h2-console (jdbc:h2:mem:activaapp)
```

El perfil por defecto usa H2 en modo MySQL y ejecuta Flyway automáticamente.

## 3. Backend con MySQL + MongoDB

```bash
docker compose -f infra/docker-compose.yml up -d
cd backend
SPRING_PROFILES_ACTIVE=prod mvn spring-boot:run
```

## 4. Frontend

```bash
cd frontend
npm install
npm run dev
# http://localhost:5173  (proxy /api -> http://localhost:8080)
```

## 5. Flujo mínimo de prueba

```bash
# Registro (RF1)
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"nombre_completo":"Ana Perez","email":"ana@correo.com","password":"Secreta123","confirmacion":"Secreta123"}'

# Login (RF2)
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"ana@correo.com","password":"Secreta123"}'

# Crear hábito (RF4) usando el token devuelto
curl -X POST http://localhost:8080/api/v1/habitos \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"nombre":"Caminar 20 min","categoria":"ACTIVIDAD_FISICA","frecuencia":"DIARIA","dias_semana":"","duracion_dias":30}'
```

## 6. Tests y build

```bash
# Suite completa backend
cd backend && mvn test

# Solo un módulo (ejemplo hábitos)
cd backend && mvn -Dtest="com.activaapp.habito.*Test" test

# Clase específica
cd backend && mvn -Dtest=HabitoUs1IntegrationTest test

cd frontend && npm run lint && npm run build
```

Convención: tests por módulo en `backend/src/test/java/com/activaapp/<modulo>/`, espejando paquete de `src/main`; tests transversales/app-wide en `backend/src/test/java/com/activaapp/`.

## 7. Usuario administrador de desarrollo

Con `APP_SEED_ADMIN=true` (default en dev) se crea:

- email: `admin@activaapp.local`
- password: `Admin1234`

Cambiar en producción. Solo el rol ADMINISTRADOR puede publicar contenidos (RF28).

## Solución de problemas

| Síntoma | Causa probable | Acción |
|---------|----------------|--------|
| `JWT_SECRET debe tener al menos 32` | secreto corto | ajustar `.env` |
| 503 en `/contenidos` | MongoDB no disponible | levantar compose o usar perfil dev (Mongo opcional) |
| CORS en frontend | API en otro host | definir `VITE_API_URL` y `app.cors.allowed-origins` |
| Flyway checksum | migración editada | nunca editar migraciones aplicadas; crear V2 |
