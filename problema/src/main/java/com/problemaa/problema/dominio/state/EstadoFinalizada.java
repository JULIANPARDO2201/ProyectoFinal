package com.problemaa.problema.dominio.state;

import com.problemaa.problema.dominio.soporte.TransicionInvalidaException;

public class EstadoFinalizada implements EstadoReserva {

    @Override
    public String nombre() {
        return "FINALIZADA";
    }

    @Override
    public boolean bloqueaAgenda() {
        return true;
    }

    @Override
    public void confirmar(Reserva reserva) {
        rechazar();
    }

    @Override
    public void cancelar(Reserva reserva) {
        rechazar();
    }

    @Override
    public void validarPago(Reserva reserva) {
        rechazar();
    }

    @Override
    public void pagar(Reserva reserva) {
        rechazar();
    }

    private void rechazar() {
        throw new TransicionInvalidaException(
                "Una reserva FINALIZADA no se puede confirmar ni pagar");
    }
}
