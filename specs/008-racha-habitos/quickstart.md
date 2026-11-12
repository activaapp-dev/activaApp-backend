# Quickstart: Racha de Hábitos

## Escenarios

1. **Sin registros** → racha 0.
2. **Cumplir hoy** → racha 1; días consecutivos → N.
3. **Saltar un día** → la racha se corta.
4. **Proteger el día** → conserva la racha; repetir → 409.
5. **Día ya cumplido** → proteger → 409.
6. **Mejor racha** → no disminuye.
7. **Alerta 20:00** → se envía una vez y respeta el límite de 004.
8. **Otro usuario** → nunca ve la racha ajena.

## Pruebas

```bash
mvn -f backend/pom.xml test -Dtest='*Racha*'
```
