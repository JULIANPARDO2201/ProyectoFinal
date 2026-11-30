package com.problemaa.problema.dominio.strategy;

import com.problemaa.problema.dominio.factorymethod.Espacio;
import com.problemaa.problema.dominio.soporte.Franja;

/** Strategy (P9). Cada tarifa sabe calcular el precio del espacio. Quien cobra no elige la fórmula. */
public interface Tarifa {

    String nombre();

    int calcular(Espacio espacio, Franja franja);
}
