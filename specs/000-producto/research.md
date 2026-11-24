# Research: ActivaApp MVP

## Decisiones técnicas

### D1. Monolito modular vs microservicios

**Decisión**: monolito modular Spring Boot con paquetes por dominio.

**Razón**: equipo de 4 personas con dedicación parcial; un solo despliegue; límites claros
para evolucionar. Microservicios multiplicarían infraestructura y coordinación sin valor
para el MVP.

**Alternativas**: microservicios por módulo (descartado por costo operativo); aplicación
serverless (descartado por la necesidad de MySQL/Mongo persistentes y JWT).

### D2. Persistencia híbrida MySQL + MongoDB

**Decisión**: MySQL para el núcleo transaccional y MongoDB para micro-contenidos.

**Razón**: el Informe General y el Manual Técnico lo definen explícitamente. Los
micro-contenidos son documentos con esquema flexible (tip/rutina/fuente); los hábitos y
registros requieren integridad relacional y agregaciones por fecha.

**Alternativas**: solo MySQL con columna JSON (descartado: incumple arquitectura y pierde
flexibilidad editorial); solo MongoDB (descartado: transacciones de registro y reportes).

### D3. Historial de hábitos append-only

**Decisión**: tabla `habito_programaciones` con vigencias y soft delete de hábitos.

**Razón**: RF6/RF7 exigen conservar registros y programación histórica sin recalcular
porcentajes pasados. Una actualización en sitio perdería la versión anterior.

**Alternativas**: versionado en JSON dentro del hábito (descartado: difícil de consultar);
tabla de auditoría genérica (descartado: complejidad innecesaria).

### D4. Seguridad JWT

**Decisión**: JWT HS256 de acceso de 30 min (RNF7/RNF22), refresh token rotativo de 7 días
con hash en base, claim `rol` y BCrypt cost 10.

**Razón**: stateless para la SPA React y Spring Security resource server. RNF7 exige refresh;
la rotación y revocación permiten cerrar sesión y detectar reutilización. La inactividad de
30 min (RNF22) revoca el refresh.

**Alternativas**: sesiones en servidor (descartado: menos natural para SPA + API);
OAuth2 externo (fuera de alcance).

### D5. Recuperación de contraseña sin proveedor de correo

**Decisión**: token aleatorio de un solo uso, hash SHA-256 en BD, vigencia 30 min. En dev se
expone el token si `APP_RESET_EXPOSE_TOKEN=true`; en prod se conectará un proveedor SMTP.

**Razón**: permite completar RF3 y probarlo sin dependencia externa.

### D6. Notificaciones push

**Decisión**: Web Push real con VAPID, service worker, suscripciones, scheduler y bitácora
de envíos dentro del MVP.

**Razón**: RF14 es Esencial y CU14/HU-12 exigen el envío. Diferirlo incumpliría el ERS; el
plan de integración 009 lo incluye en F3.

### D7. Modo académico derivado

**Decisión**: no persistir el modo; calcularlo al consultar a partir de `periodos_academicos`
en zona `America/Bogota`.

**Razón**: RF29 exige recálculo inmediato al editar fechas; derivarlo evita inconsistencias.

### D8. Frontend sin kit de UI

**Decisión**: React + CSS propio con variables de diseño.

**Razón**: MVP pequeño, control total de accesibilidad y responsive (RNF2/RNF3), sin peso de
una librería. Si el diseño crece, se evalúa adoptar un kit en una spec posterior.

## Riesgos

| Riesgo | Impacto | Mitigación |
|--------|---------|------------|
| Push no entregado (navegador cerrado) | RF14 parcial | Bitácora `OMITIDA`/`ERROR`; documentar límite de Web Push |
| Mongo caído | contenidos no disponibles | 503 controlado; core sigue en MySQL |
| Doble envío de registro | cuentas duplicadas | UNIQUE case-insensitive + captura de race |
| Zona horaria | racha/modo incorrectos | cálculos siempre con `America/Bogota` |
| Historial >6 meses | rendimiento | límite de ventana + índices por fecha |
