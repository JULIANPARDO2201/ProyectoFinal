package com.problemaa.problema.dominio.decorator;

/**
 * Decorator (P4). Envuelve otro concepto de precio y le suma un servicio.
 * Los extras se combinan en cualquier orden porque cada uno envuelve al anterior.
 */
public abstract class ExtraServicio implements ConceptoPrecio {

    private final ConceptoPrecio envuelto;

    protected ExtraServicio(ConceptoPrecio envuelto) {
        this.envuelto = envuelto;
    }

    protected abstract String nombreVisible();

    protected abstract int recargo();

    @Override
    public String descripcion() {
        return envuelto.descripcion() + " + " + nombreVisible();
    }

    @Override
    public int precio() {
        return envuelto.precio() + recargo();
    }
}
