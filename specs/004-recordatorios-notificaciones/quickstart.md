# Quickstart: Recordatorios y Notificaciones

## Escenarios

1. **Configurar** mensaje, hora `20:30` y días 1–5 → "Recordatorio configurado
   correctamente.".
2. **Sin permiso** → se solicita antes de guardar.
3. **Desactivar** recordatorio → no envía, no se elimina; reactivar lo restaura.
4. **Global off** → no se envía nada, aunque el hábito esté activo.
5. **Límite 5** → la sexta del día se omite y se registra `OMITIDA/LIMITE`; a las 00:00
   Bogotá se reinicia.
6. **Límite 0 o 6** → 400 y se conserva el anterior.
7. **Eliminar hábito** → sus recordatorios quedan inactivos.
8. **Push** → incluye el nombre del hábito; sin permiso → `OMITIDA/SIN_PERMISO`.
9. **Historial** → muestra estado y motivo de cada intento.

## Pruebas

```bash
mvn -f backend/pom.xml test -Dtest='*Recordatorio*,*Push*,*Notificacion*'
```
