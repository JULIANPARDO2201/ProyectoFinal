package com.problemaa.problema.dominio.chain;

import com.problemaa.problema.dominio.soporte.ReglaNegocioException;

public class ValidadorAforo extends ManejadorValidacion {

    @Override
    public void manejar(SolicitudValidacion solicitud) {
        int asistentes = solicitud.getAsistentes();
        int capacidad = solicitud.getEspacio().getCapacidad();
        if (asistentes < 1) {
            throw new ReglaNegocioException("Debe indicar al menos un asistente");
        }
        if (asistentes > capacidad) {
            throw new ReglaNegocioException("El espacio " + solicitud.getEspacio().getNombre()
                    + " admite hasta " + capacidad + " asistentes");
        }
        pasarAlSiguiente(solicitud);
    }
}
