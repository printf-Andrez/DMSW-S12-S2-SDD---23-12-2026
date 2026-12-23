# Plan técnico · HU-01

## Decisiones

- Clase `Reserva` (objeto simple): número, estudiante, laboratorio, inicio y fin.
- Clase `ServicioReservas` con el método `public Reserva reservar(String estudiante, String laboratorio, LocalDateTime inicio, int horas)`.
- Las reservas se guardan en una lista en memoria (no hay base de datos en esta versión).
- Datos inválidos (CA-02, CA-03) lanzan `IllegalArgumentException`; conflictos con el estado del sistema (CA-04, CA-05) lanzan `IllegalStateException`.
- Constantes `HORA_APERTURA`, `HORA_CIERRE` y `MAX_RESERVAS_POR_ESTUDIANTE` para no repetir números en el código.

## Pruebas

- Archivo `src/test/java/reservas/ReservarTest.java`, una prueba por criterio (CA-03 tiene dos: antes de las 07:00 y después de las 21:00).
