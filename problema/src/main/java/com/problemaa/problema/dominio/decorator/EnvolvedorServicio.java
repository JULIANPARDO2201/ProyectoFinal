package com.problemaa.problema.dominio.decorator;

/** Permite registrar un extra en la configuración sin que el catálogo conozca la clase concreta. */
@FunctionalInterface
public interface EnvolvedorServicio {

    ConceptoPrecio envolver(ConceptoPrecio base);
}
