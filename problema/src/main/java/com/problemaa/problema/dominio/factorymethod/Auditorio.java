package com.problemaa.problema.dominio.factorymethod;

public class Auditorio extends Espacio {

    public Auditorio(String codigo, String nombre) {
        super(codigo, nombre);
    }

    @Override
    public String getTipo() {
        return "AUDITORIO";
    }

    @Override
    public int getCapacidad() {
        return 80;
    }

    @Override
    public int getTarifaHora() {
        return 120_000;
    }

    @Override
    public int getTarifaDia() {
        return 700_000;
    }

    @Override
    public int getDuracionMinimaMinutos() {
        return 120;
    }

    @Override
    public boolean admiteReservaPorDia() {
        return true;
    }

    @Override
    public int minimoAsistentesOcasional() {
        return 10;
    }
}
