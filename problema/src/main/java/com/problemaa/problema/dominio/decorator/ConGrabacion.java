package com.problemaa.problema.dominio.decorator;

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
