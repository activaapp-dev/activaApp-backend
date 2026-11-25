# Quickstart: Racha de Hábitos

## Escenarios

1. **Sin registros** → racha 0.
2. **Cumplir hoy** → racha 1; días consecutivos → N.
3. **Saltar un día** → la racha se corta.
4. **Período de alta carga activo** → la racha no se corta automáticamente.
5. **Proteger con `hasta` fuera del período** → 400.
6. **Repetir protección** → idempotente (200).
7. **Mejor racha** → no disminuye.
8. **Alerta 20:00** → se envía una vez y respeta el límite de 004.
9. **Otro usuario** → nunca ve la racha ajena.

## Pruebas

```bash
mvn -f backend/pom.xml test -Dtest='*Racha*'
```
