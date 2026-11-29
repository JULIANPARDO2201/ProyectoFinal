package com.problemaa.problema.dominio;

/** Strategy (P9). Cada tarifa sabe calcular el precio del espacio. Quien cobra no elige la fórmula. */
public interface Tarifa {

    String nombre();

    int calcular(Espacio espacio, Franja franja);
}
