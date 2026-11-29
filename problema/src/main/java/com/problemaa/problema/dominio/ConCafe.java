package com.problemaa.problema.dominio;

public class ConCafe extends ExtraServicio {

    public ConCafe(ConceptoPrecio envuelto) {
        super(envuelto);
    }

    @Override
    protected String nombreVisible() {
        return "cafe";
    }

    @Override
    protected int recargo() {
        return 8_000;
    }
}
