package com.problemaa.problema.dominio.adapter;

public class ResultadoPago {

    private final boolean aprobado;
    private final String referencia;
    private final String detalle;

    public ResultadoPago(boolean aprobado, String referencia, String detalle) {
        this.aprobado = aprobado;
        this.referencia = referencia;
        this.detalle = detalle;
    }

    public boolean isAprobado() {
        return aprobado;
    }

    public String getReferencia() {
        return referencia;
    }

    public String getDetalle() {
        return detalle;
    }
}
