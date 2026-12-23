
# Plan técnico · HU-02

## Decisiones

- Clase `ServicioReservas` con el método `public void cancelar(int idReserva, String estudiante, LocalDateTime ahora)`.
- La hora actual se recibe como parámetro (`LocalDateTime ahora`), sin llamar a `LocalDateTime.now()`, para que las pruebas fijen el instante de cancelación.
- Datos inválidos o no autorizados (CA-08) lanzan `IllegalArgumentException`; conflictos con el estado del sistema (CA-07) lanzan `IllegalStateException`; recursos inexistentes (CA-09) lanzan `NoSuchElementException`:
  - **CA-07** (cancelación tardía): `IllegalStateException("Solo se puede cancelar con al menos 1 hora de anticipación.")`
  - **CA-08** (reserva de otra persona): `IllegalArgumentException("Solo quien hizo la reserva puede cancelarla")`
  - **CA-09** (reserva inexistente): `NoSuchElementException("La reserva no existe.")`
- Orden de validación en `cancelar`: primero CA-09 (existencia), luego CA-08 (dueño), después CA-07 (anticipación mínima de 1 hora) y finalmente CA-06 (cancelar y liberar).

## Pruebas

- Archivo `src/test/java/reservas/CancelarTest.java`, con pruebas para CA-06 (incluyendo el borde de exactamente 1 hora antes), CA-07, CA-08 y CA-09.
