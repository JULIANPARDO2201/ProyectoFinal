package com.problemaa.problema.dominio.soporte;

/** El cliente pidió algo que no cumple una regla de negocio. La capa web lo traduce a 400. */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
