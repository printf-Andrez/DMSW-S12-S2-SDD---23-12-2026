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
    public static final int MAX_RESERVAS_POR_ESTUDIANTE = 2;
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