package com.problemaa.problema.dominio;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Repositorio en memoria. El enunciado no pide base de datos. */
public class RepositorioReservas {

    private final Map<String, Reserva> porId = new LinkedHashMap<>();

    public synchronized void guardar(Reserva reserva) {
        porId.put(reserva.getId(), reserva);
    }

    public synchronized Optional<Reserva> buscar(String id) {
        return Optional.ofNullable(porId.get(id));
    }

    public synchronized boolean haySolapamiento(String codigoEspacio, Franja franja) {
        for (Reserva reserva : porId.values()) {
            if (reserva.bloqueaAgenda(codigoEspacio, franja)) {
                return true;
            }
        }
        return false;
    }
}
