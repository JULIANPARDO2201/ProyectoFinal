package com.problemaa.problema.dominio.strategy;

import com.problemaa.problema.dominio.factorymethod.Espacio;
import com.problemaa.problema.dominio.soporte.Franja;

/** El miembro paga un porcentaje de la tarifa por hora. 70 significa que paga el 70 %. */
public class TarifaMembresia implements Tarifa {

    private final int porcentaje;

    public TarifaMembresia(int porcentaje) {
        this.porcentaje = porcentaje;
    }

    @Override
    public String nombre() {
        return "tarifa membresia";
    }

    @Override
    public int calcular(Espacio espacio, Franja franja) {
        int porHora = espacio.getTarifaHora() * franja.minutos() / 60;
        return porHora * porcentaje / 100;
    }
}
