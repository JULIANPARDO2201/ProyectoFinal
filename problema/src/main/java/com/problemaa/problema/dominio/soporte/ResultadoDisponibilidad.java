package com.problemaa.problema.dominio.soporte;

import com.problemaa.problema.dominio.factorymethod.Espacio;

/** Respuesta de la consulta de disponibilidad, sin lanzar excepciones. */
public class ResultadoDisponibilidad {

    private final String codigo;
    private final Franja franja;
    private final boolean disponible;
    private final String motivo;
    private final String origenCalendario;

    private ResultadoDisponibilidad(String codigo, Franja franja, boolean disponible, String motivo,
            String origenCalendario) {
        this.codigo = codigo;
        this.franja = franja;
        this.disponible = disponible;
        this.motivo = motivo;
        this.origenCalendario = origenCalendario;
    }

    public static ResultadoDisponibilidad libre(Espacio espacio, Franja franja, String origen) {
        return new ResultadoDisponibilidad(espacio.getCodigo(), franja, true, "Libre", origen);
    }

    public static ResultadoDisponibilidad ocupado(Espacio espacio, Franja franja, String motivo, String origen) {
        return new ResultadoDisponibilidad(espacio.getCodigo(), franja, false, motivo, origen);
    }

    public String getCodigo() {
        return codigo;
    }

    public Franja getFranja() {
        return franja;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public String getMotivo() {
        return motivo;
    }

    public String getOrigenCalendario() {
        return origenCalendario;
    }
}
