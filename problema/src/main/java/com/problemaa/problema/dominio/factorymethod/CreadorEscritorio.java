package com.problemaa.problema.dominio.factorymethod;

public class CreadorEscritorio extends CreadorEspacio {

    @Override
    protected Espacio crear(String codigo, String nombre) {
        return new Escritorio(codigo, nombre);
    }
}
