package com.problemaa.problema.dominio.proxy;

public class ResultadoCalendario {

    private final boolean libre;
    private final String origen;
    //Origen indica de dónde salió la respuesta de disponibilidad del calendario: si se consultó al sistema externo o si salió de la caché del Proxy.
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
