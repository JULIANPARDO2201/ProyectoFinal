package com.problemaa.problema.dominio.soporte;

/** La franja choca con otra reserva o con el calendario externo. La capa web lo traduce a 409. */
public class ConflictoReservaException extends RuntimeException {

    public ConflictoReservaException(String mensaje) {
        super(mensaje);
    }
}
