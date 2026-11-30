package com.problemaa.problema.dominio.factorymethod;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.problemaa.problema.dominio.soporte.RecursoNoEncontradoException;

/** Catálogo en memoria de los espacios que se pueden reservar. */
public class CatalogoEspacios {

    private final Map<String, Espacio> espacios = new LinkedHashMap<>();

    public void registrar(Espacio espacio) {
        if (espacios.containsKey(espacio.getCodigo())) {
            throw new IllegalStateException("Ya existe un espacio con codigo " + espacio.getCodigo());
        }
        espacios.put(espacio.getCodigo(), espacio);
    }

    public Espacio buscar(String codigo) {
        Espacio espacio = espacios.get(codigo);
        if (espacio == null) {
            throw new RecursoNoEncontradoException("Espacio no encontrado: " + codigo);
        }
        return espacio;
    }

    public List<Espacio> listar() {
        return List.copyOf(espacios.values());
    }

    public int cantidad() {
        return espacios.size();
    }

    public List<String> codigos() {
        return new ArrayList<>(espacios.keySet());
    }
}
