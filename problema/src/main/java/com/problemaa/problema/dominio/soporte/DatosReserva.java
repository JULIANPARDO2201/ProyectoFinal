package com.problemaa.problema.dominio.soporte;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** Datos crudos con los que se pide una reserva, antes de validar y de armar el precio. */
public class DatosReserva {

    private final String codigoEspacio;
    private final LocalDate fecha;
    private final LocalTime inicio;
    private final LocalTime fin;
    private final int asistentes;
    private final List<String> servicios;
    private final String notas;
    private final String nombreCliente;
    private final String correoCliente;
    private final String tipoCliente;
    private final String modalidad;

    public DatosReserva(String codigoEspacio, LocalDate fecha, LocalTime inicio, LocalTime fin,
            int asistentes, List<String> servicios, String notas, String nombreCliente,
            String correoCliente, String tipoCliente, String modalidad) {
        this.codigoEspacio = codigoEspacio;
        this.fecha = fecha;
        this.inicio = inicio;
        this.fin = fin;
        this.asistentes = asistentes;
        this.servicios = servicios == null ? List.of() : List.copyOf(servicios);
        this.notas = notas == null ? "" : notas;
        this.nombreCliente = nombreCliente;
        this.correoCliente = correoCliente;
        this.tipoCliente = tipoCliente;
        this.modalidad = modalidad;
    }

    public String getCodigoEspacio() {
        return codigoEspacio;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public LocalTime getInicio() {
        return inicio;
    }

    public LocalTime getFin() {
        return fin;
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
}
