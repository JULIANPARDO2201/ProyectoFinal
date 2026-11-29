package com.problemaa.problema.dominio;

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
