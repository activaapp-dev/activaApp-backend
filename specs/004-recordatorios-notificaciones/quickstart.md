# Quickstart: Recordatorios y Notificaciones

## Escenarios

1. **Configurar** mensaje, hora `20:30` y días 1–5 → "Recordatorio configurado
   correctamente.". Frecuencia diaria = `1,2,3,4,5,6,7`.
2. **Sin permiso** → se solicita antes de guardar.
3. **Desactivar** recordatorio → no envía, no se elimina; reactivar lo restaura si el hábito
   y el interruptor global siguen activos.
4. **Desactivar hábito** → todos sus recordatorios dejan de enviar sin borrarse; sus estados
   individuales se conservan. Reactivar el hábito no reactiva los recordatorios apagados.
5. **Global off** → no se envía nada, aunque el hábito y el recordatorio estén activos.
6. **Límite 5** → la sexta notificación del día se omite y se registra `OMITIDA/LIMITE`; a
   las 00:00 Bogotá se reinicia.
7. **Límite 0 u 11** → 400 con "El límite debe estar entre 1 y 10." y se conserva el anterior
   (A-7).
8. **Sexto recordatorio activo** → se guarda; no hay tope de activos, solo de envíos (A-3).
9. **Más recordatorios que cupo** → se atienden por hora ascendente y, en empate, por ID
   ascendente; los omitidos no se reprograman (A-10).
10. **Eliminar hábito** → soft delete y recordatorios inactivos; se conserva el historial
    (CP11.13/CP6.3).
11. **Push** → incluye mensaje configurado y nombre del hábito; sin permiso →
    `OMITIDA/SIN_PERMISO`.
12. **Historial** → muestra estado y motivo de cada intento.

## Pruebas

```bash
mvn -f backend/pom.xml test -Dtest='*Recordatorio*,*Push*,*Notificacion*'
```
