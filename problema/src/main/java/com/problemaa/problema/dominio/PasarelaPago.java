package com.problemaa.problema.dominio;

/** Contrato de cobro de NodoCowork. No conoce el formato de la pasarela externa. */
public interface PasarelaPago {

    ResultadoPago cobrar(SolicitudPago solicitud);
}
