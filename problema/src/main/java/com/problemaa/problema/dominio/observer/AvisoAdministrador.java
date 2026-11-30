package com.problemaa.problema.dominio.observer;

import com.problemaa.problema.dominio.state.Reserva;

/** Observador: deja constancia en la consola del servidor, como aviso al administrador. */
public class AvisoAdministrador implements ObservadorReserva {

    @Override
    public void actualizar(EventoReserva evento) {
        System.out.println("[Administrador] Reserva " + evento.getIdReserva()
                + " ahora esta " + evento.getEstado()
                + ". Total $" + evento.getTotal()
                + ". " + evento.getDescripcion());
    }
}
