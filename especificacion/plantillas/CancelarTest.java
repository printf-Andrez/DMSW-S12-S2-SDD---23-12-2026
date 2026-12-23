package reservas;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.time.LocalDateTime;

import org.junit.Test;

/** Pruebas de la HU-02 · Cancelar una reserva. */
public class CancelarTest {

    private final ServicioReservas servicio = new ServicioReservas();
    private final LocalDateTime jueves9am = LocalDateTime.of(2026, 12, 10, 9, 0);

    @Test
    public void cancelarConAnticipacionLiberaElLaboratorio() {
        // Verifica: CA-06
        // Dado que Ana tiene una reserva el jueves a las 09:00
        Reserva r = servicio.reservar("ana", "LAB-1", jueves9am, 2);
        // Cuando la cancela el jueves a las 07:00 (2 horas antes)
        servicio.cancelar(r.getId(), "ana", jueves9am.minusHours(2));
        // Entonces la reserva desaparece, el laboratorio queda libre y ya no cuenta para su límite
        assertNull(servicio.buscar(r.getId()));
        assertTrue(servicio.estaLibre("LAB-1", jueves9am, jueves9am.plusHours(2)));
        assertTrue(servicio.reservasDe("ana").isEmpty());
    }

    @Test
    public void cancelarTardeSeRechaza() {
        // Verifica: CA-07
        fail("Pendiente: escribir la prueba de CA-07");
    }

    @Test
    public void cancelarReservaDeOtroSeRechaza() {
        // Verifica: CA-08
        fail("Pendiente: escribir la prueba de CA-08");
    }

    @Test
    public void cancelarReservaInexistenteSeRechaza() {
        // Verifica: CA-09
        fail("Pendiente: escribir la prueba de CA-09");
    }
}
