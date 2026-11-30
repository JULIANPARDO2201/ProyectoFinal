package com.problemaa.problema.dominio.soporte;

/** La transición de estado no está permitida. La capa web lo traduce a 409. */
public class TransicionInvalidaException extends RuntimeException {

    public TransicionInvalidaException(String mensaje) {
        super(mensaje);
    }
}
