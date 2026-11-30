package com.problemaa.problema.dominio.state;

/**
 * State (P11). Cada estado concreto decide qué transiciones acepta.
 * Agregar un estado nuevo no obliga a retocar los métodos de Reserva.
 */
public interface EstadoReserva {

    String nombre();

    boolean bloqueaAgenda();

    void confirmar(Reserva reserva);

    void cancelar(Reserva reserva);

    void validarPago(Reserva reserva);

    void pagar(Reserva reserva);
}
