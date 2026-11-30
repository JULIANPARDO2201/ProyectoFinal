package com.problemaa.problema.dominio.chain;

import com.problemaa.problema.dominio.soporte.ReglaNegocioException;

public class ValidadorHorario extends ManejadorValidacion {

    private final ReglasHorario reglas;

    public ValidadorHorario(ReglasHorario reglas) {
        this.reglas = reglas;
    }

    @Override
    public void manejar(SolicitudValidacion solicitud) {
        String problema = reglas.problemaDeFranja(solicitud.getEspacio(), solicitud.getFranja());
        if (problema != null) {
            throw new ReglaNegocioException(problema);
        }
        String dia = reglas.problemaDeDiaCompleto(
                solicitud.getEspacio(), solicitud.getFranja(), solicitud.getModalidad());
        if (dia != null) {
            throw new ReglaNegocioException(dia);
        }
        pasarAlSiguiente(solicitud);
    }
}
