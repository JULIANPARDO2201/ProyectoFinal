package com.problemaa.problema.dominio.chain;

/**
 * Chain of Responsibility (P10). Cada eslabón revisa una regla y, si pasa,
 * entrega la solicitud al siguiente. El orden se arma en la configuración.
 */
public abstract class ManejadorValidacion {

    private ManejadorValidacion siguiente;

    public ManejadorValidacion encadenar(ManejadorValidacion siguiente) {
        this.siguiente = siguiente;
        return siguiente;
    }

    public abstract void manejar(SolicitudValidacion solicitud);

    protected void pasarAlSiguiente(SolicitudValidacion solicitud) {
        if (siguiente != null) {
            siguiente.manejar(solicitud);
        }
    }
}
