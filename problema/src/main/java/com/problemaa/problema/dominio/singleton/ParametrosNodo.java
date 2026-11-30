package com.problemaa.problema.dominio.singleton;

import java.time.DayOfWeek;
import java.time.LocalTime;

/**
 * Singleton (P3). El consecutivo de reservas y el horario de atención son
 * parámetros de toda la aplicación: si existieran dos instancias, dos reservas
 * podrían recibir el mismo identificador o validarse contra horarios distintos.
 * El constructor privado cierra esa puerta. No es un atajo para variables
 * globales; solo viven aquí datos que deben ser únicos.
 */
public class ParametrosNodo {

    private static ParametrosNodo instancia;

    private int consecutivo;

    private ParametrosNodo() {
        this.consecutivo = 0;
    }

    public static synchronized ParametrosNodo obtenerInstancia() {
        if (instancia == null) {
            instancia = new ParametrosNodo();
        }
        return instancia;
    }

    public synchronized String siguienteCodigo() {
        consecutivo++;
        return "NC-" + consecutivo;
    }

    public boolean abre(DayOfWeek dia) {
        return dia != DayOfWeek.SUNDAY;
    }

    public LocalTime apertura(DayOfWeek dia) {
        if (dia == DayOfWeek.SATURDAY) {
            return LocalTime.of(9, 0);
        }
        if (dia == DayOfWeek.SUNDAY) {
            return null;
        }
        return LocalTime.of(8, 0);
    }

    public LocalTime cierre(DayOfWeek dia) {
        if (dia == DayOfWeek.SATURDAY) {
            return LocalTime.of(13, 0);
        }
        if (dia == DayOfWeek.SUNDAY) {
            return null;
        }
        return LocalTime.of(18, 0);
    }

    public String horarioTexto() {
        return "lunes a viernes 08:00-18:00, sabados 09:00-13:00, domingo cerrado";
    }
}
