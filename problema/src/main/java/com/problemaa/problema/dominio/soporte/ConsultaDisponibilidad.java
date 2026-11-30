package com.problemaa.problema.dominio.soporte;

import com.problemaa.problema.dominio.proxy.Calendario;
import com.problemaa.problema.dominio.factorymethod.Espacio;
import com.problemaa.problema.dominio.chain.ReglasHorario;
import com.problemaa.problema.dominio.proxy.ResultadoCalendario;

/**
 * Reúne la agenda local y el calendario externo. La usa tanto la consulta
 * (F1) como el eslabón de disponibilidad de la cadena (F2).
 */
public class ConsultaDisponibilidad {

    private final RepositorioReservas repositorio;
    private final Calendario calendario;
    private final ReglasHorario reglas;

    public ConsultaDisponibilidad(RepositorioReservas repositorio, Calendario calendario, ReglasHorario reglas) {
        this.repositorio = repositorio;
        this.calendario = calendario;
        this.reglas = reglas;
    }

    public ResultadoDisponibilidad consultar(Espacio espacio, Franja franja) {
        String horario = reglas.problemaDeFranja(espacio, franja);
        if (horario != null) {
            return ResultadoDisponibilidad.ocupado(espacio, franja, horario, "horario");
        }
        if (repositorio.haySolapamiento(espacio.getCodigo(), franja)) {
            return ResultadoDisponibilidad.ocupado(
                    espacio, franja, "El espacio ya tiene una reserva en esa franja", "reservas");
        }
        ResultadoCalendario externo = calendario.consultar(espacio.getCodigo(), franja);
        if (!externo.isLibre()) {
            return ResultadoDisponibilidad.ocupado(
                    espacio, franja, "El calendario externo bloquea esa franja (mantenimiento)", externo.getOrigen());
        }
        return ResultadoDisponibilidad.libre(espacio, franja, externo.getOrigen());
    }

    public void exigirLibre(Espacio espacio, Franja franja) {
        if (repositorio.haySolapamiento(espacio.getCodigo(), franja)) {
            throw new ConflictoReservaException("El espacio ya tiene una reserva en esa franja");
        }
        ResultadoCalendario externo = calendario.consultar(espacio.getCodigo(), franja);
        if (!externo.isLibre()) {
            throw new ConflictoReservaException("El calendario externo bloquea esa franja (mantenimiento)");
        }
    }
}
