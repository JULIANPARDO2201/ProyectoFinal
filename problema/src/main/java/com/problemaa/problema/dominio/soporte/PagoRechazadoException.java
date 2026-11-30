package com.problemaa.problema.dominio.soporte;

/** La pasarela rechazó el cobro. La reserva no cambia de estado. La capa web lo traduce a 400. */
public class PagoRechazadoException extends RuntimeException {

    public PagoRechazadoException(String mensaje) {
        super(mensaje);
    }
}
