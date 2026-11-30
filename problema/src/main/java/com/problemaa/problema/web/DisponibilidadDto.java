package com.problemaa.problema.web;

import com.problemaa.problema.dominio.soporte.ResultadoDisponibilidad;
import java.time.LocalDate;
import java.time.LocalTime;

public record DisponibilidadDto(
        String codigo,
        LocalDate fecha,
        LocalTime inicio,
        LocalTime fin,
        boolean disponible,
        String motivo,
        String origenCalendario) {

    public static DisponibilidadDto desde(ResultadoDisponibilidad resultado) {
        return new DisponibilidadDto(
                resultado.getCodigo(),
                resultado.getFranja().getFecha(),
                resultado.getFranja().getInicio(),
                resultado.getFranja().getFin(),
                resultado.isDisponible(),
                resultado.getMotivo(),
                resultado.getOrigenCalendario());
    }
}
