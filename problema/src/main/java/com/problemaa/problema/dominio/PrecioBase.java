package com.problemaa.problema.dominio;

/** Precio del espacio, ya calculado por la tarifa, antes de los servicios adicionales. */
public class PrecioBase implements ConceptoPrecio {

    private final String texto;
    private final int monto;

    public PrecioBase(Espacio espacio, Tarifa tarifa, Franja franja) {
        this.monto = tarifa.calcular(espacio, franja);
        this.texto = espacio.getNombre() + ", " + tarifa.nombre() + " (" + franja.minutos() + " min)";
    }

    @Override
    public String descripcion() {
        return texto;
    }

    @Override
    public int precio() {
        return monto;
    }
}
