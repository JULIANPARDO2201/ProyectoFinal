package com.problemaa.problema.dominio.decorator;

public class ConProyector extends ExtraServicio {

    public ConProyector(ConceptoPrecio envuelto) {
        super(envuelto);
    }

    @Override
    protected String nombreVisible() {
        return "proyector";
    }

    @Override
    protected int recargo() {
        return 15_000;
    }
}
