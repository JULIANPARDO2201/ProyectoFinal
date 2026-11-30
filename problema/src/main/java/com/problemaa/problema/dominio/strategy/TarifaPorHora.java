package com.problemaa.problema.dominio.strategy;

import com.problemaa.problema.dominio.factorymethod.Espacio;
import com.problemaa.problema.dominio.soporte.Franja;

public class TarifaPorHora implements Tarifa {

    @Override
    public String nombre() {
        return "tarifa por hora";
    }

    @Override
    public int calcular(Espacio espacio, Franja franja) {
        return espacio.getTarifaHora() * franja.minutos() / 60;
    }
}
