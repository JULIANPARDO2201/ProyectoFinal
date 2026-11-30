package com.problemaa.problema.dominio.chain;

import com.problemaa.problema.dominio.soporte.ReglaNegocioException;

public class ValidadorMembresia extends ManejadorValidacion {

    @Override
    public void manejar(SolicitudValidacion solicitud) {
        String tipo = solicitud.getTipoCliente();
        String modalidad = solicitud.getModalidad();
        if (!"OCASIONAL".equals(tipo) && !"MIEMBRO".equals(tipo)) {
            throw new ReglaNegocioException("Tipo de cliente no valido. Use OCASIONAL o MIEMBRO");
        }
        if (!"HORA".equals(modalidad) && !"DIA".equals(modalidad) && !"PROMOCION".equals(modalidad)) {
            throw new ReglaNegocioException("Modalidad no valida. Use HORA, DIA o PROMOCION");
        }
        if (solicitud.getNombreCliente() == null || solicitud.getNombreCliente().isBlank()) {
            throw new ReglaNegocioException("Debe indicar el nombre del cliente");
        }
        String correo = solicitud.getCorreoCliente();
        if (correo == null || !correo.contains("@")) {
            throw new ReglaNegocioException("Debe indicar un correo del cliente");
        }
        int minimo = solicitud.getEspacio().minimoAsistentesOcasional();
        if ("OCASIONAL".equals(tipo) && solicitud.getAsistentes() < minimo) {
            throw new ReglaNegocioException(
                    "Un cliente ocasional debe reservar " + solicitud.getEspacio().getNombre()
                            + " con al menos " + minimo + " asistentes. Los miembros no tienen ese minimo");
        }
        pasarAlSiguiente(solicitud);
    }
}
