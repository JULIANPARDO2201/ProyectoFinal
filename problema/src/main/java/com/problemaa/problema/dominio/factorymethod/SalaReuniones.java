package com.problemaa.problema.dominio.factorymethod;

public class SalaReuniones extends Espacio {

    public SalaReuniones(String codigo, String nombre) {
        super(codigo, nombre);
    }

    @Override
    public String getTipo() {
        return "SALA";
    }

    @Override
    public int getCapacidad() {
        return 8;
    }

    @Override
    public int getTarifaHora() {
        return 35_000;
    }

    @Override
    public int getTarifaDia() {
        return 200_000;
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
