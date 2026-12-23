
# HU-02 · Cancelar una reserva

**Como** estudiante **quiero** cancelar una reserva de laboratorio **para** liberar el espacio y no consumir mi límite de reservas.

## Criterios de aceptación

- **CA-06 · Cancelación a tiempo.** Dado que un estudiante tiene una reserva activa en un laboratorio, cuando solicita cancelarla con al menos 1 hora de anticipación respecto al inicio (incluyendo exactamente 1 hora antes), entonces el sistema cancela la reserva, el laboratorio queda libre en ese horario y la reserva deja de contar para el límite del estudiante.
  [NECESITA ACLARACIÓN: ¿con cuánta anticipación mínima se puede cancelar una reserva?]
  [NECESITA ACLARACIÓN: después de cancelar, ¿qué pasa con el laboratorio y con el límite de reservas del estudiante?]
- **CA-07 · Cancelación tardía.** Dado que un estudiante tiene una reserva activa en un laboratorio, cuando solicita cancelarla con menos de 1 hora de anticipación respecto al inicio, entonces el sistema rechaza la cancelación con el mensaje «Solo se puede cancelar con al menos 1 hora de anticipación.».
- **CA-08 · Reserva de otra persona.** Dado que existe una reserva activa perteneciente a otro estudiante, cuando un estudiante distinto intenta cancelarla, entonces el sistema rechaza la cancelación con el mensaje «Solo quien hizo la reserva puede cancelarla».
  [NECESITA ACLARACIÓN: ¿puede un estudiante cancelar la reserva de otro? ¿Qué mensaje se muestra?]
- **CA-09 · Reserva inexistente.** Dado que no existe una reserva con el identificador o referencia proporcionada, cuando se solicita cancelarla, entonces el sistema rechaza la cancelación con el mensaje «La reserva no existe.».

## Fuera de alcance

- Reprogramar o modificar el horario de una reserva existente (ni cancelaciones por parte de administradores/personal del laboratorio).
