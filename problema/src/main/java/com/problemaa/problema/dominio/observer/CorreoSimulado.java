package com.problemaa.problema.dominio.observer;

/** Observador: simula el envío de un correo. No abre una conexión real. */
public class CorreoSimulado implements ObservadorReserva {

    @Override
    public void actualizar(EventoReserva evento) {
        System.out.println("[Correo] Para " + evento.getCorreo()
                + ": tu reserva " + evento.getIdReserva()
                + " quedo " + evento.getEstado() + ".");
    }
}
