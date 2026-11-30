package com.problemaa.problema.dominio.adapter;

import com.problemaa.problema.dominio.facade.NodoCowork;

/** Contrato de cobro de NodoCowork. No conoce el formato de la pasarela externa. */
public interface PasarelaPago {

    ResultadoPago cobrar(SolicitudPago solicitud);
}
