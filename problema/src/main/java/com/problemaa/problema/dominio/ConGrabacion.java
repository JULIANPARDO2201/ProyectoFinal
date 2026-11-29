package com.problemaa.problema.dominio;

public class ConGrabacion extends ExtraServicio {

    public ConGrabacion(ConceptoPrecio envuelto) {
        super(envuelto);
    }

    @Override
    protected String nombreVisible() {
        return "grabacion";
    }

    @Override
    protected int recargo() {
        return 40_000;
    }
}
