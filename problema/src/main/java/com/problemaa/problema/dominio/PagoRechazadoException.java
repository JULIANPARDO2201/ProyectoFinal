package com.problemaa.problema.dominio;

/** La pasarela rechazó el cobro. La reserva no cambia de estado. La capa web lo traduce a 400. */
public class PagoRechazadoException extends RuntimeException {

    public PagoRechazadoException(String mensaje) {
        super(mensaje);
    }
}
