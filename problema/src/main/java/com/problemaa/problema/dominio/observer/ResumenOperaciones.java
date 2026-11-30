package com.problemaa.problema.dominio.observer;

/**
 * Observador que alimenta GET /api/resumen. Los ingresos solo suman cuando
 * la reserva se finaliza (el pago fue aceptado).
 */
public class ResumenOperaciones implements ObservadorReserva {

    private int reservasCreadas;
    private int reservasConfirmadas;
    private int reservasCanceladas;
    private int reservasFinalizadas;
    private int ingresos;

    @Override
    public synchronized void actualizar(EventoReserva evento) {
        switch (evento.getTipo()) {
            case CREADA -> reservasCreadas++;
            case CONFIRMADA -> reservasConfirmadas++;
            case CANCELADA -> reservasCanceladas++;
            case FINALIZADA -> {
                reservasFinalizadas++;
                ingresos += evento.getTotal();
            }
        }
    }

    public synchronized Snapshot snapshot() {
        return new Snapshot(reservasCreadas, reservasConfirmadas, reservasCanceladas, reservasFinalizadas, ingresos);
    }

    public static final class Snapshot {
        private final int reservasCreadas;
        private final int reservasConfirmadas;
        private final int reservasCanceladas;
        private final int reservasFinalizadas;
        private final int ingresos;

        public Snapshot(int reservasCreadas, int reservasConfirmadas, int reservasCanceladas,
                int reservasFinalizadas, int ingresos) {
            this.reservasCreadas = reservasCreadas;
            this.reservasConfirmadas = reservasConfirmadas;
            this.reservasCanceladas = reservasCanceladas;
            this.reservasFinalizadas = reservasFinalizadas;
            this.ingresos = ingresos;
        }

        public int getReservasCreadas() {
            return reservasCreadas;
        }

        public int getReservasConfirmadas() {
            return reservasConfirmadas;
        }

        public int getReservasCanceladas() {
            return reservasCanceladas;
        }

        public int getReservasFinalizadas() {
            return reservasFinalizadas;
        }

        public int getIngresos() {
            return ingresos;
        }
    }
}
