package com.problemaa.problema.dominio;

public class TarifaPorDia implements Tarifa {

    @Override
    public String nombre() {
        return "tarifa por dia";
    }

    @Override
    public int calcular(Espacio espacio, Franja franja) {
        return espacio.getTarifaDia();
    }
}
