package com.problemaa.problema.dominio.state;

import com.problemaa.problema.dominio.soporte.TransicionInvalidaException;

public class EstadoPendiente implements EstadoReserva {

    @Override
    public String nombre() {
        return "PENDIENTE";
    }

    @Override
    public boolean bloqueaAgenda() {
        return true;
    }

    @Override
    public void confirmar(Reserva reserva) {
        reserva.cambiarEstado(new EstadoConfirmada());
    }

    @Override
    public void cancelar(Reserva reserva) {
        reserva.cambiarEstado(new EstadoCancelada());
    }

    @Override
    public void validarPago(Reserva reserva) {
        throw new TransicionInvalidaException(
                "No se puede pagar una reserva PENDIENTE. Primero confirmela");
    }

    @Override
    public void pagar(Reserva reserva) {
        throw new TransicionInvalidaException(
                "No se puede pagar una reserva PENDIENTE. Primero confirmela");
    }
}
