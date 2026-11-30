package com.problemaa.problema.dominio.observer;

import com.problemaa.problema.dominio.state.Reserva;

/** Aviso que reciben los observadores cuando una reserva cambia. */
public class EventoReserva {

    private final TipoEvento tipo;
    private final String idReserva;
    private final String correo;
    private final String descripcion;
    private final int total;
    private final String estado;

    public EventoReserva(TipoEvento tipo, Reserva reserva) {
        this.tipo = tipo;
        this.idReserva = reserva.getId();
        this.correo = reserva.getCorreoCliente();
        this.descripcion = reserva.getDescripcionPrecio();
        this.total = reserva.getTotal();
        this.estado = reserva.getEstado();
    }

    public TipoEvento getTipo() {
        return tipo;
    }

    public String getIdReserva() {
        return idReserva;
    }

    public String getCorreo() {
        return correo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public int getTotal() {
        return total;
    }

    public String getEstado() {
        return estado;
    }
}
