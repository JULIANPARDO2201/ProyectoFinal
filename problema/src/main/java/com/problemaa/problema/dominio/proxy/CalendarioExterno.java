package com.problemaa.problema.dominio.proxy;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import com.problemaa.problema.dominio.soporte.Franja;

/**
 * Simula un calendario externo lento. No se puede modificar su formato:
 * el Proxy lo envuelve y el resto del sistema no habla con esta clase.
 */
public class CalendarioExterno implements Calendario {

    private final List<FranjaBloqueada> bloqueos = new ArrayList<>();

    public CalendarioExterno() {
        bloqueos.add(new FranjaBloqueada(
                "SAL-01",
                new Franja(LocalDate.of(2026, 12, 24), LocalTime.of(8, 0), LocalTime.of(12, 0))));
    }

    @Override
    public ResultadoCalendario consultar(String codigoEspacio, Franja franja) {
        System.out.println("[Calendario externo] consulta " + codigoEspacio + " "
                + franja.getFecha() + " " + franja.getInicio() + "-" + franja.getFin());
        try {
            Thread.sleep(40);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        for (FranjaBloqueada bloqueo : bloqueos) {
            if (bloqueo.codigo.equals(codigoEspacio) && bloqueo.franja.seSolapaCon(franja)) {
                return new ResultadoCalendario(false, "calendario-externo");
            }
        }
        return new ResultadoCalendario(true, "calendario-externo");
    }

    private static final class FranjaBloqueada {
        private final String codigo;
        private final Franja franja;

        private FranjaBloqueada(String codigo, Franja franja) {
            this.codigo = codigo;
            this.franja = franja;
        }
    }
}
