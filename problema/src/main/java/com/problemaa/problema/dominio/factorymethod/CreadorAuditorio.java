package com.problemaa.problema.dominio.factorymethod;

public class CreadorAuditorio extends CreadorEspacio {

    @Override
    protected Espacio crear(String codigo, String nombre) {
        return new Auditorio(codigo, nombre);
    }
}
