package com.problemaa.problema.dominio.chain;

import com.problemaa.problema.dominio.factorymethod.Espacio;
import com.problemaa.problema.dominio.soporte.Franja;

/**
 * Lo que recorre la cadena de validación. Ya trae el espacio resuelto y los
 * textos normalizados (mayúsculas, listas limpias).
 */
public class SolicitudValidacion {

    private final Espacio espacio;
    private final Franja franja;
    private final int asistentes;
    private final String tipoCliente;
    private final String modalidad;
    private final String nombreCliente;
    private final String correoCliente;

    public SolicitudValidacion(Espacio espacio, Franja franja, int asistentes, String tipoCliente,
            String modalidad, String nombreCliente, String correoCliente) {
        this.espacio = espacio;
        this.franja = franja;
        this.asistentes = asistentes;
        this.tipoCliente = tipoCliente;
        this.modalidad = modalidad;
        this.nombreCliente = nombreCliente;
        this.correoCliente = correoCliente;
    }

    public Espacio getEspacio() {
        return espacio;
    }

    public Franja getFranja() {
        return franja;
    }

    public int getAsistentes() {
        return asistentes;
    }

    public String getTipoCliente() {
        return tipoCliente;
    }

    public String getModalidad() {
        return modalidad;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public String getCorreoCliente() {
        return correoCliente;
    }
}
