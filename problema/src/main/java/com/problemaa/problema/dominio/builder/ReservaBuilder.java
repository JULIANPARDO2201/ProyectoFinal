package com.problemaa.problema.dominio.builder;

import com.problemaa.problema.dominio.decorator.ConceptoPrecio;
import com.problemaa.problema.dominio.factorymethod.Espacio;
import com.problemaa.problema.dominio.state.Reserva;
import com.problemaa.problema.dominio.soporte.Franja;
import java.util.ArrayList;
import java.util.List;

/**
 * Builder (P1). La reserva tiene muchos datos y varios son opcionales
 * (notas, servicios, referencia de pago). Se arma paso a paso y el constructor
 * de Reserva queda cerrado: solo el builder puede usarlo.
 */
public class ReservaBuilder {

    private Espacio espacio;
    private Franja franja;
    private int asistentes;
    private List<String> servicios = List.of();
    private String notas = "";
    private String nombreCliente;
    private String correoCliente;
    private String tipoCliente;
    private String modalidad;
    private String id;
    private int subtotal;
    private int total;
    private String descripcionPrecio;

    public ReservaBuilder conEspacio(Espacio espacio) {
        this.espacio = espacio;
        return this;
    }

    public ReservaBuilder conFranja(Franja franja) {
        this.franja = franja;
        return this;
    }

    public ReservaBuilder conAsistentes(int asistentes) {
        this.asistentes = asistentes;
        return this;
    }

    public ReservaBuilder conServicios(List<String> servicios) {
        this.servicios = servicios == null ? List.of() : new ArrayList<>(servicios);
        return this;
    }

    public ReservaBuilder conNotas(String notas) {
        this.notas = notas == null ? "" : notas;
        return this;
    }

    public ReservaBuilder conCliente(String nombre, String correo, String tipoCliente) {
        this.nombreCliente = nombre;
        this.correoCliente = correo;
        this.tipoCliente = tipoCliente;
        return this;
    }

    public ReservaBuilder conModalidad(String modalidad) {
        this.modalidad = modalidad;
        return this;
    }

    public ReservaBuilder conId(String id) {
        this.id = id;
        return this;
    }

    public ReservaBuilder conPrecio(int subtotal, ConceptoPrecio concepto) {
        this.subtotal = subtotal;
        this.total = concepto.precio();
        this.descripcionPrecio = concepto.descripcion();
        return this;
    }

    public Reserva construir() {
        if (id == null || espacio == null || franja == null || descripcionPrecio == null) {
            throw new IllegalStateException("La reserva esta incompleta y no se puede construir");
        }
        return new Reserva(this);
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
        return servicios;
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

    public String getId() {
        return id;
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
}
