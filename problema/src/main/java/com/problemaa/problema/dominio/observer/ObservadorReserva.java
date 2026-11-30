package com.problemaa.problema.dominio.observer;

/** Observer (P12). Quien se suscribe se entera sin que la reserva lo conozca por nombre. */
public interface ObservadorReserva {

    void actualizar(EventoReserva evento);
}
