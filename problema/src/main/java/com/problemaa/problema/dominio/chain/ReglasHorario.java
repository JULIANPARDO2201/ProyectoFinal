package com.problemaa.problema.dominio.chain;

import java.time.DayOfWeek;
import com.problemaa.problema.dominio.factorymethod.Espacio;
import com.problemaa.problema.dominio.soporte.Franja;
import com.problemaa.problema.dominio.facade.NodoCowork;
import com.problemaa.problema.dominio.singleton.ParametrosNodo;

/** Reglas de horario compartidas por la cadena y por la consulta de disponibilidad. */
public class ReglasHorario {

    public String problemaDeFranja(Espacio espacio, Franja franja) {
        if (franja.getFecha() == null || franja.getInicio() == null || franja.getFin() == null) {
            return "Debe indicar fecha, hora de inicio y hora de fin";
        }
        if (!franja.getInicio().isBefore(franja.getFin())) {
            return "La hora de inicio debe ser anterior a la hora de fin";
        }
        ParametrosNodo parametros = ParametrosNodo.obtenerInstancia();
        DayOfWeek dia = franja.getFecha().getDayOfWeek();
        if (!parametros.abre(dia)) {
            return "NodoCowork no atiende ese dia. Horario: " + parametros.horarioTexto();
        }
        if (franja.getInicio().isBefore(parametros.apertura(dia)) || franja.getFin().isAfter(parametros.cierre(dia))) {
            return "La franja debe estar dentro del horario de atencion ("
                    + parametros.apertura(dia) + " a " + parametros.cierre(dia) + ")";
        }
        if (franja.minutos() < espacio.getDuracionMinimaMinutos()) {
            return espacio.getNombre() + " exige una duracion minima de "
                    + (espacio.getDuracionMinimaMinutos() / 60) + " hora(s)";
        }
        return null;
    }

    public String problemaDeDiaCompleto(Espacio espacio, Franja franja, String modalidad) {
        if (!"DIA".equals(modalidad)) {
            return null;
        }
        if (!espacio.admiteReservaPorDia()) {
            return espacio.getNombre() + " no admite reserva por dia";
        }
        ParametrosNodo parametros = ParametrosNodo.obtenerInstancia();
        DayOfWeek dia = franja.getFecha().getDayOfWeek();
        if (!franja.getInicio().equals(parametros.apertura(dia)) || !franja.getFin().equals(parametros.cierre(dia))) {
            return "La reserva por dia debe cubrir todo el horario: "
                    + parametros.apertura(dia) + " a " + parametros.cierre(dia);
        }
        return null;
    }
}
