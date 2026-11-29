package com.problemaa.problema.web;

/** JSON de entrada de POST /api/reservas/{id}/pago. */
public record PagoSolicitud(String medio, String referencia) {
}
