package com.problemaa.problema.web;

import com.problemaa.problema.dominio.factorymethod.Espacio;

public record EspacioDto(
        String codigo,
        String nombre,
        String tipo,
        int capacidad,
        int tarifaHora,
        int tarifaDia,
        int duracionMinimaHoras,
        boolean admiteReservaPorDia) {

    public static EspacioDto desde(Espacio espacio) {
        return new EspacioDto(
                espacio.getCodigo(),
                espacio.getNombre(),
                espacio.getTipo(),
                espacio.getCapacidad(),
                espacio.getTarifaHora(),
                espacio.getTarifaDia(),
                espacio.getDuracionMinimaMinutos() / 60,
                espacio.admiteReservaPorDia());
    }
}
