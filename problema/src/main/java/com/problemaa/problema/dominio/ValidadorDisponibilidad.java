package com.problemaa.problema.dominio;

public class ValidadorDisponibilidad extends ManejadorValidacion {

    private final ConsultaDisponibilidad consulta;

    public ValidadorDisponibilidad(ConsultaDisponibilidad consulta) {
        this.consulta = consulta;
    }

    @Override
    public void manejar(SolicitudValidacion solicitud) {
        consulta.exigirLibre(solicitud.getEspacio(), solicitud.getFranja());
        pasarAlSiguiente(solicitud);
    }
}
