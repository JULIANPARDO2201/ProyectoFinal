package com.problemaa.problema.dominio.adapter;

public class SolicitudPago {

    private final String idReserva;
    private final int montoPesos;
    private final String medio;
    private final String referenciaCliente;

    public SolicitudPago(String idReserva, int montoPesos, String medio, String referenciaCliente) {
        this.idReserva = idReserva;
        this.montoPesos = montoPesos;
        this.medio = medio;
        this.referenciaCliente = referenciaCliente;
    }

    public String getIdReserva() {
        return idReserva;
    }

    public int getMontoPesos() {
        return montoPesos;
    }

    public String getMedio() {
        return medio;
    }

    public String getReferenciaCliente() {
        return referenciaCliente;
    }
}
