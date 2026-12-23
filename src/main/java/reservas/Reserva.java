package reservas;

import java.time.LocalDateTime;

/** Una reserva de un laboratorio por un estudiante. Objeto simple: las reglas viven en ServicioReservas. */
public class Reserva {

    private final int id;
    private final String estudiante;
    private final String laboratorio;
    private final LocalDateTime inicio;
    private final LocalDateTime fin;

    public Reserva(int id, String estudiante, String laboratorio, LocalDateTime inicio, LocalDateTime fin) {
        this.id = id;
        this.estudiante = estudiante;
        this.laboratorio = laboratorio;
        this.inicio = inicio;
        this.fin = fin;
    }

    public int getId() { return id; }
    public String getEstudiante() { return estudiante; }
    public String getLaboratorio() { return laboratorio; }
    public LocalDateTime getInicio() { return inicio; }
    public LocalDateTime getFin() { return fin; }

    /** true si esta reserva se cruza en el tiempo con el intervalo [inicio, fin). */
    public boolean seCruzaCon(LocalDateTime otroInicio, LocalDateTime otroFin) {
        return inicio.isBefore(otroFin) && otroInicio.isBefore(fin);
    }
}
