package com.problemaa.problema.dominio.strategy;

import com.problemaa.problema.dominio.factorymethod.Espacio;
import com.problemaa.problema.dominio.soporte.Franja;

/** Promoción de temporada: el cliente paga un porcentaje de la tarifa por hora. */
public class TarifaPromocion implements Tarifa {

    private final int porcentaje;

    public TarifaPromocion(int porcentaje) {
        this.porcentaje = porcentaje;
    }

    @Override
    public String nombre() {
        return "tarifa promocion";
    }

    @Override
    public int calcular(Espacio espacio, Franja franja) {
        int porHora = espacio.getTarifaHora() * franja.minutos() / 60;
        return porHora * porcentaje / 100;
    }
}
