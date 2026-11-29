package com.problemaa.problema.dominio;

public class EstadoCancelada implements EstadoReserva {

    @Override
    public String nombre() {
        return "CANCELADA";
    }

    @Override
    public boolean bloqueaAgenda() {
        return false;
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
                "Una reserva CANCELADA no se puede confirmar ni pagar");
    }
}
