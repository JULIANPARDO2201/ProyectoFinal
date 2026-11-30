package com.problemaa.problema.dominio.state;

import com.problemaa.problema.dominio.soporte.TransicionInvalidaException;

public class EstadoConfirmada implements EstadoReserva {

    @Override
    public String nombre() {
        return "CONFIRMADA";
    }

    @Override
    public boolean bloqueaAgenda() {
        return true;
    }

    @Override
    public void confirmar(Reserva reserva) {
        throw new TransicionInvalidaException("La reserva ya esta CONFIRMADA");
    }

    @Override
    public void cancelar(Reserva reserva) {
        reserva.cambiarEstado(new EstadoCancelada());
    }

    @Override
    public void validarPago(Reserva reserva) {
        // Confirmada sí se puede cobrar. La transición ocurre en pagar().
    }

    @Override
    public void pagar(Reserva reserva) {
        reserva.cambiarEstado(new EstadoFinalizada());
    }
}
