package com.problemaa.problema.web;

import com.problemaa.problema.dominio.soporte.DatosReserva;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** JSON de entrada de POST /api/reservas. */
public record ReservaSolicitud(
        String codigoEspacio,
        LocalDate fecha,
        LocalTime inicio,
        LocalTime fin,
        int asistentes,
        List<String> servicios,
        String notas,
        String nombreCliente,
        String correoCliente,
        String tipoCliente,
        String modalidad) {

    public ReservaSolicitud {
        if (servicios == null) {
            servicios = List.of();
        }
        if (notas == null) {
            notas = "";
        }
    }

    public DatosReserva aDatos() {
        return new DatosReserva(
                codigoEspacio,
                fecha,
                inicio,
                fin,
                asistentes,
                servicios,
                notas,
                nombreCliente,
                correoCliente,
                tipoCliente,
                modalidad);
    }
}
