package com.problemaa.problema.dominio.proxy;

public class ResultadoCalendario {

    private final boolean libre;
    private final String origen;

    public ResultadoCalendario(boolean libre, String origen) {
        this.libre = libre;
        this.origen = origen;
    }

    public boolean isLibre() {
        return libre;
    }

    public String getOrigen() {
        return origen;
    }
}
