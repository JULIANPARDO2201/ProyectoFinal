package com.problemaa.problema.dominio.state;

import com.problemaa.problema.dominio.builder.ReservaBuilder;
import com.problemaa.problema.dominio.factorymethod.Espacio;
import com.problemaa.problema.dominio.soporte.Franja;
import java.util.ArrayList;
import java.util.List;

/**
 * Contexto del patrón State (P11). Guarda la reserva y le delega confirmar,
 * cancelar y pagar al estado actual. Empieza en PENDIENTE, que ella misma crea.
 * Se construye con ReservaBuilder (P1).
 */
public class Reserva {

    private final String id;
    private final Espacio espacio;
    private final Franja franja;
    private final int asistentes;
    private final List<String> servicios;
    private final String notas;
    private final String nombreCliente;
    private final String correoCliente;
    private final String tipoCliente;
    private final String modalidad;
    private final int subtotal;
    private final int total;
    private final String descripcionPrecio;
    private EstadoReserva estado;
    private String referenciaPago;

    public Reserva(ReservaBuilder builder) {
        this.id = builder.getId();
        this.espacio = builder.getEspacio();
        this.franja = builder.getFranja();
        this.asistentes = builder.getAsistentes();
        this.servicios = List.copyOf(builder.getServicios());
        this.notas = builder.getNotas();
        this.nombreCliente = builder.getNombreCliente();
        this.correoCliente = builder.getCorreoCliente();
        this.tipoCliente = builder.getTipoCliente();
        this.modalidad = builder.getModalidad();
        this.subtotal = builder.getSubtotal();
        this.total = builder.getTotal();
        this.descripcionPrecio = builder.getDescripcionPrecio();
        this.estado = new EstadoPendiente();
    }

    public void confirmar() {
        estado.confirmar(this);
    }

    public void cancelar() {
        estado.cancelar(this);
    }

    public void validarQuePuedePagar() {
        estado.validarPago(this);
    }

    public void pagar() {
        estado.pagar(this);
    }

    void cambiarEstado(EstadoReserva nuevo) {
        System.out.println("[Estado] " + id + ": " + estado.nombre() + " -> " + nuevo.nombre());
        this.estado = nuevo;
    }

    public void registrarReferenciaPago(String referenciaPago) {
        this.referenciaPago = referenciaPago;
    }

    public boolean bloqueaAgenda(String codigoEspacio, Franja otra) {
        if (!estado.bloqueaAgenda()) {
            return false;
        }
        return espacio.getCodigo().equals(codigoEspacio) && franja.seSolapaCon(otra);
    }

    public String getId() {
        return id;
    }

    public Espacio getEspacio() {
        return espacio;
    }

    public Franja getFranja() {
        return franja;
    }

    public int getAsistentes() {
        return asistentes;
    }

    public List<String> getServicios() {
        return new ArrayList<>(servicios);
    }

    public String getNotas() {
        return notas;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public String getCorreoCliente() {
        return correoCliente;
    }

    public String getTipoCliente() {
        return tipoCliente;
    }

    public String getModalidad() {
        return modalidad;
    }

    public int getSubtotal() {
        return subtotal;
    }

    public int getTotal() {
        return total;
    }

    public String getDescripcionPrecio() {
        return descripcionPrecio;
    }

    public String getEstado() {
        return estado.nombre();
    }

    public String getReferenciaPago() {
        return referenciaPago;
    }
}
