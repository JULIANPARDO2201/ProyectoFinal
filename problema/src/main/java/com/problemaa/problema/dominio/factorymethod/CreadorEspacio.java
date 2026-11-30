package com.problemaa.problema.dominio.factorymethod;

/**
 * Factory Method (P2). El código que publica un espacio no elige la clase
 * concreta: cada creador responde a crear(). Un tipo nuevo es una subclase
 * nueva, sin tocar a las que ya existen.
 */
public abstract class CreadorEspacio {

    public final Espacio publicar(String codigo, String nombre) {
        Espacio espacio = crear(codigo, nombre);
        System.out.println("[Fabrica] " + espacio.getTipo() + " listo: " + espacio.getCodigo()
                + " (" + espacio.getNombre() + ")");
        return espacio;
    }

    protected abstract Espacio crear(String codigo, String nombre);
}
