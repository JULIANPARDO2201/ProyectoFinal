package com.problemaa.problema.dominio.soporte;

/** El recurso pedido no existe. La capa web lo traduce a 404. */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
