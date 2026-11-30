package com.problemaa.problema.dominio.factorymethod;

public class Escritorio extends Espacio {

    public Escritorio(String codigo, String nombre) {
        super(codigo, nombre);
    }

    @Override
    public String getTipo() {
        return "ESCRITORIO";
    }

    @Override
    public int getCapacidad() {
        return 1;
    }

    @Override
    public int getTarifaHora() {
        return 8_000;
    }

    @Override
    public int getTarifaDia() {
        return 50_000;
    }

    @Override
    public int getDuracionMinimaMinutos() {
        return 60;
    }

    @Override
    public boolean admiteReservaPorDia() {
        return true;
    }
}
