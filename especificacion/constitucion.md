# Constitución del proyecto

Principios que toda especificación, plan y código de este proyecto debe cumplir.
El pipeline revisa automáticamente los principios 2, 3 y 4.

1. **La especificación es la fuente de verdad.** Ningún comportamiento cambia sin cambiar antes la especificación.
2. **Todo criterio es verificable.** Cada criterio de aceptación se escribe con la forma *Dado / cuando / entonces*.
3. **Todo criterio tiene su prueba.** Cada criterio tiene al menos una prueba JUnit marcada con `// Verifica: CA-xx`.
4. **No se adivina.** Lo que no se sabe se marca `[NECESITA ACLARACIÓN: pregunta]` y se le pregunta al cliente. Una especificación con preguntas abiertas no se implementa.
5. **Las reglas de negocio viven en `ServicioReservas`.** `Reserva` es un objeto simple, sin reglas.
6. **La hora actual se recibe como parámetro.** La lógica no llama a `LocalDateTime.now()`, para que las pruebas puedan fijar la hora.
7. **Los mensajes de error están en español y los define la especificación.**
