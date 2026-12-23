# HU-01 · Reservar un laboratorio

**Como** estudiante **quiero** reservar un laboratorio de computación por 1 o 2 horas **para** tener un equipo asegurado cuando necesito practicar.

## Criterios de aceptación

- **CA-01 · Reserva válida.** Dado un laboratorio libre, cuando un estudiante lo reserva por 1 o 2 horas dentro del horario, entonces la reserva queda registrada a su nombre con un número único y el laboratorio deja de estar libre en ese horario.
- **CA-02 · Duración no permitida.** Dado cualquier laboratorio, cuando un estudiante intenta reservar por menos de 1 hora o más de 2 horas, entonces el sistema rechaza la reserva con el mensaje «La reserva debe durar 1 o 2 horas».
- **CA-03 · Fuera de horario.** Dado el horario de atención de 07:00 a 21:00, cuando una reserva empieza antes de las 07:00, no empieza en hora exacta o termina después de las 21:00, entonces el sistema la rechaza con el mensaje «Las reservas son en horas exactas entre las 07:00 y las 21:00».
- **CA-04 · Laboratorio ocupado.** Dado un laboratorio con una reserva, cuando otro estudiante intenta reservarlo en un horario que se cruza, entonces el sistema la rechaza con el mensaje «El laboratorio ya está reservado en ese horario».
- **CA-05 · Límite por estudiante.** Dado un estudiante que ya tiene 2 reservas, cuando intenta hacer una tercera, entonces el sistema la rechaza con el mensaje «Ya tienes el máximo de 2 reservas».

## Fuera de alcance

- Reservas recurrentes (todas las semanas).
- Reservas de docentes.
