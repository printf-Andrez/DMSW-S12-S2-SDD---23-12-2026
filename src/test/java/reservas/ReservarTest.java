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
    public void terceraReservaDelMismoEstudianteSeRechaza() {
        // Verifica: CA-05
        servicio.reservar("ana", "LAB-1", jueves9am, 1);
        servicio.reservar("ana", "LAB-2", jueves9am, 1);
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> servicio.reservar("ana", "LAB-3", jueves9am, 1));
        assertEquals("Ya tienes el máximo de 2 reservas", e.getMessage());
    }
}
