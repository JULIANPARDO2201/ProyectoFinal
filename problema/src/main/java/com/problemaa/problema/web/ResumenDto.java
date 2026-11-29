package com.problemaa.problema.web;

import com.problemaa.problema.dominio.ResumenOperaciones;

public record ResumenDto(
        int reservasCreadas,
        int reservasConfirmadas,
        int reservasCanceladas,
        int reservasFinalizadas,
        int ingresos) {

    public static ResumenDto desde(ResumenOperaciones.Snapshot snapshot) {
        return new ResumenDto(
                snapshot.getReservasCreadas(),
                snapshot.getReservasConfirmadas(),
                snapshot.getReservasCanceladas(),
                snapshot.getReservasFinalizadas(),
                snapshot.getIngresos());
    }
}
