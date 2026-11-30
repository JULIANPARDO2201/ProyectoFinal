package com.problemaa.problema.dominio.decorator;

public class ConTecnico extends ExtraServicio {

    public ConTecnico(ConceptoPrecio envuelto) {
        super(envuelto);
    }

    @Override
    protected String nombreVisible() {
        return "tecnico de apoyo";
    }

    @Override
    protected int recargo() {
        return 50_000;
    }
}
