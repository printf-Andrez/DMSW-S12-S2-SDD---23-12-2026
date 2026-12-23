
# Plan técnico · HU-02

## Decisiones

- Método nuevo en `ServicioReservas`: `public void cancelar(int idReserva, String estudiante, LocalDateTime ahora)`
- Cómo se obtiene la hora actual (ver principio 6 de la constitución): recibiendo `LocalDateTime ahora` como parámetro en `cancelar`, sin llamar a `LocalDateTime.now()`.
- Qué excepción se lanza en cada criterio de rechazo (CA-07, CA-08, CA-09):
  - **CA-07** (cancelación tardía): `IllegalStateException("Solo se puede cancelar con al menos 1 hora de anticipación.")`
  - **CA-08** (reserva de otra persona): `IllegalArgumentException("Solo quien hizo la reserva puede cancelarla")`
  - **CA-09** (reserva inexistente): `NoSuchElementException("La reserva no existe.")`

## Pruebas

- Archivo de pruebas: `src/test/java/reservas/CancelarTest.java`
