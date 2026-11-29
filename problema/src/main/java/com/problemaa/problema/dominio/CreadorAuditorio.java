package com.problemaa.problema.dominio;

public class CreadorAuditorio extends CreadorEspacio {

    @Override
    protected Espacio crear(String codigo, String nombre) {
        return new Auditorio(codigo, nombre);
    }
}
