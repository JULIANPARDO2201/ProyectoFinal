package com.problemaa.problema.dominio.proxy;

import com.problemaa.problema.dominio.soporte.Franja;

/** Contrato de nuestro dominio para preguntar si una franja está libre afuera. */
public interface Calendario {

    ResultadoCalendario consultar(String codigoEspacio, Franja franja);
}
