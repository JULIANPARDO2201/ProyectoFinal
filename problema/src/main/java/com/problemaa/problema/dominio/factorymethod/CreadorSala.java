package com.problemaa.problema.dominio.factorymethod;

public class CreadorSala extends CreadorEspacio {

    @Override
    protected Espacio crear(String codigo, String nombre) {
        return new SalaReuniones(codigo, nombre);
    }
}
