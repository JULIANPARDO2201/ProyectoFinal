package com.problemaa.problema.dominio.soporte;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

/** Intervalo de una reserva: un día y una hora de inicio y de fin. */
public class Franja {

    private final LocalDate fecha;
    private final LocalTime inicio;
    private final LocalTime fin;

    public Franja(LocalDate fecha, LocalTime inicio, LocalTime fin) {
        this.fecha = fecha;
        this.inicio = inicio;
        this.fin = fin;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public LocalTime getInicio() {
        return inicio;
    }

    public LocalTime getFin() {
        return fin;
    }

    public int minutos() {
        if (inicio == null || fin == null) {
            return 0;
        }
        return (int) Duration.between(inicio, fin).toMinutes();
    }

    /** Dos franjas del mismo día se solapan si sus intervalos se cruzan. Las que se tocan en un extremo no. */
    public boolean seSolapaCon(Franja otra) {
        if (fecha == null || otra.fecha == null || !fecha.equals(otra.fecha)) {
            return false;
        }
        if (inicio == null || fin == null || otra.inicio == null || otra.fin == null) {
            return false;
        }
        return inicio.isBefore(otra.fin) && otra.inicio.isBefore(fin);
    }
}
