package reservas;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;

import java.time.LocalDateTime;

import org.junit.Test;

/**
 * Pruebas de la HU-01 · Reservar un laboratorio.
 * Cada prueba indica qué criterio de aceptación verifica con un comentario "Verifica: CA-xx".
 * Así el pipeline sabe qué criterio está cubierto por qué prueba.
 */
public class ReservarTest {

    private final ServicioReservas servicio = new ServicioReservas();
    private final LocalDateTime jueves9am = LocalDateTime.of(2026, 12, 10, 9, 0);

    @Test
    public void reservaValidaQuedaRegistrada() {
        // Verifica: CA-01
        // Dado un laboratorio libre
        // Cuando Ana lo reserva el jueves de 09:00 a 11:00
        Reserva r = servicio.reservar("ana", "LAB-1", jueves9am, 2);
        // Entonces la reserva queda registrada a su nombre y el laboratorio ya no está libre
        assertEquals(1, r.getId());
        assertEquals("ana", r.getEstudiante());
        assertEquals(jueves9am.plusHours(2), r.getFin());
        assertFalse(servicio.estaLibre("LAB-1", jueves9am, jueves9am.plusHours(1)));
    }

    @Test
    public void reservaDeTresHorasSeRechaza() {
        // Verifica: CA-02
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> servicio.reservar("ana", "LAB-1", jueves9am, 3));
        assertEquals("La reserva debe durar 1 o 2 horas", e.getMessage());
    }

    @Test
    public void reservaQueTerminaDespuesDeLasNueveSeRechaza() {
        // Verifica: CA-03
        LocalDateTime jueves8pm = LocalDateTime.of(2026, 12, 10, 20, 0);
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> servicio.reservar("ana", "LAB-1", jueves8pm, 2));
        assertEquals("Las reservas son en horas exactas entre las 07:00 y las 21:00", e.getMessage());
    }

    @Test
    public void reservaQueEmpiezaAntesDeLasSieteSeRechaza() {
        // Verifica: CA-03
        LocalDateTime jueves6am = LocalDateTime.of(2026, 12, 10, 6, 0);
        assertThrows(IllegalArgumentException.class, () -> servicio.reservar("ana", "LAB-1", jueves6am, 1));
    }

    @Test
    public void laboratorioOcupadoSeRechaza() {
        // Verifica: CA-04
        servicio.reservar("ana", "LAB-1", jueves9am, 2);
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> servicio.reservar("luis", "LAB-1", jueves9am.plusHours(1), 1));
        assertEquals("El laboratorio ya está reservado en ese horario", e.getMessage());
    }

    @Test
    public void cuartaReservaDelMismoEstudianteSeRechaza() {
        // Verifica: CA-05
        servicio.reservar("ana", "LAB-1", jueves9am, 1);
        servicio.reservar("ana", "LAB-2", jueves9am, 1);
        servicio.reservar("ana", "LAB-3", jueves9am, 1);
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> servicio.reservar("ana", "LAB-4", jueves9am, 1));
        assertEquals("Ya tienes el máximo de 3 reservas", e.getMessage());
    }
}
```[cite: 16]

### 2. `src/main/java/reservas/ServicioReservas.java`

```java
package reservas;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Reglas de negocio del sistema de reservas de laboratorios.
 * Cada regla corresponde a un criterio de aceptación de la especificación
 * (carpeta especificacion/). Si cambias una regla, cambia primero la especificación.
 */
public class ServicioReservas {

    public static final int HORA_APERTURA = 7;
    public static final int HORA_CIERRE = 21;
    public static final int MAX_RESERVAS_POR_ESTUDIANTE = 3;
    public static final long ANTICIPACION_MINIMA_MINUTOS = 60;

    private final List<Reserva> reservas = new ArrayList<>();
    private int siguienteId = 1;

    /** HU-01 · Reservar un laboratorio (CA-01 a CA-05). */
    public Reserva reservar(String estudiante, String laboratorio, LocalDateTime inicio, int horas) {
        // CA-02: la reserva dura 1 o 2 horas
        if (horas < 1 || horas > 2) {
            throw new IllegalArgumentException("La reserva debe durar 1 o 2 horas");
        }
        LocalDateTime fin = inicio.plusHours(horas);

        // CA-03: dentro del horario de atención, en horas exactas
        boolean empiezaATiempo = inicio.getHour() >= HORA_APERTURA && inicio.getMinute() == 0;
        boolean terminaATiempo = !fin.isAfter(inicio.toLocalDate().atTime(HORA_CIERRE, 0));
        if (!empiezaATiempo || !terminaATiempo) {
            throw new IllegalArgumentException("Las reservas son en horas exactas entre las 07:00 y las 21:00");
        }

        // CA-04: el laboratorio no puede estar ocupado en ese horario
        for (Reserva r : reservas) {
            if (r.getLaboratorio().equals(laboratorio) && r.seCruzaCon(inicio, fin)) {
                throw new IllegalStateException("El laboratorio ya está reservado en ese horario");
            }
        }

        // CA-05: máximo de reservas por estudiante
        if (reservasDe(estudiante).size() >= MAX_RESERVAS_POR_ESTUDIANTE) {
            throw new IllegalStateException("Ya tienes el máximo de " + MAX_RESERVAS_POR_ESTUDIANTE + " reservas");
        }

        // CA-01: la reserva se registra con un número único
        Reserva nueva = new Reserva(siguienteId++, estudiante, laboratorio, inicio, fin);
        reservas.add(nueva);
        return nueva;
    }

    /** Reservas registradas de un estudiante. */
    public List<Reserva> reservasDe(String estudiante) {
        List<Reserva> resultado = new ArrayList<>();
        for (Reserva r : reservas) {
            if (r.getEstudiante().equals(estudiante)) {
                resultado.add(r);
            }
        }
        return resultado;
    }

    /** Busca una reserva por su número; devuelve null si no existe. */
    public Reserva buscar(int idReserva) {
        for (Reserva r : reservas) {
            if (r.getId() == idReserva) {
                return r;
            }
        }
        return null;
    }

    /** true si el laboratorio no tiene reservas que se crucen con [inicio, fin). */
    public boolean estaLibre(String laboratorio, LocalDateTime inicio, LocalDateTime fin) {
        for (Reserva r : reservas) {
            if (r.getLaboratorio().equals(laboratorio) && r.seCruzaCon(inicio, fin)) {
                return false;
            }
        }
        return true;
    }

    /** HU-02 · Cancelar una reserva (CA-06 a CA-09). */
    public void cancelar(int idReserva, String estudiante, LocalDateTime ahora) {
        // CA-09: reserva inexistente
        Reserva reserva = buscar(idReserva);
        if (reserva == null) {
            throw new NoSuchElementException("La reserva no existe.");
        }

        // CA-08: reserva de otra persona
        if (!reserva.getEstudiante().equals(estudiante)) {
            throw new IllegalArgumentException("Solo quien hizo la reserva puede cancelarla");
        }

        // CA-07: cancelación tardía (menos de 1 hora de anticipación)
        long minutosAnticipacion = Duration.between(ahora, reserva.getInicio()).toMinutes();
        if (minutosAnticipacion < ANTICIPACION_MINIMA_MINUTOS) {
            throw new IllegalStateException("Solo se puede cancelar con al menos 1 hora de anticipación.");
        }

        // CA-06: cancelar reserva, liberar horario y actualizar límite
        reservas.remove(reserva);
    }
}
```[cite: 14]

### Orden de commits para evidenciar la misión
1. **Especificación:** actualiza `especificacion/HU-01-reservar/spec.md` a 3 reservas máximas en CA-05 → `git commit` + `git push`.
2. **Prueba:** sube solo `src/test/java/reservas/ReservarTest.java` → `git commit` + `git push` (Etapa 1 en verde, Etapa 2 en rojo con `CA-05` en `NO CUMPLE`).
3. **Código:** sube `src/main/java/reservas/ServicioReservas.java` → `git commit` + `git push` (todo en verde y **9 de 9** en la especificación viva).