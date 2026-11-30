package com.problemaa.problema.web;

import com.problemaa.problema.dominio.state.Reserva;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** JSON de salida de una reserva. Contrato público, separado del objeto de dominio. */
public record ReservaDto(
        String id,
        String codigoEspacio,
        String nombreEspacio,
        String tipoEspacio,
        LocalDate fecha,
        LocalTime inicio,
        LocalTime fin,
        int asistentes,
        List<String> servicios,
        String notas,
        String nombreCliente,
        String correoCliente,
        String tipoCliente,
        String modalidad,
        String descripcionPrecio,
        int subtotal,
        int total,
        String estado,
        String referenciaPago) {

    public static ReservaDto desde(Reserva reserva) {
        return new ReservaDto(
                reserva.getId(),
                reserva.getEspacio().getCodigo(),
                reserva.getEspacio().getNombre(),
                reserva.getEspacio().getTipo(),
                reserva.getFranja().getFecha(),
                reserva.getFranja().getInicio(),
                reserva.getFranja().getFin(),
                reserva.getAsistentes(),
                reserva.getServicios(),
                reserva.getNotas(),
                reserva.getNombreCliente(),
                reserva.getCorreoCliente(),
                reserva.getTipoCliente(),
                reserva.getModalidad(),
                reserva.getDescripcionPrecio(),
                reserva.getSubtotal(),
                reserva.getTotal(),
                reserva.getEstado(),
                reserva.getReferenciaPago());
    }
}
