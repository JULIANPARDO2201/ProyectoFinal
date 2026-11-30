package com.problemaa.problema.dominio.strategy;

import java.util.HashMap;
import java.util.Map;
import com.problemaa.problema.dominio.soporte.ReglaNegocioException;

/**
 * Elige la estrategia con una tabla (tipo de cliente + modalidad).
 * La fórmula no está en un if: está en la clase de tarifa que devuelve la tabla.
 */
public class CatalogoTarifas {

    private final Map<String, Tarifa> tarifas = new HashMap<>();

    public CatalogoTarifas(Tarifa porHora, Tarifa porDia, Tarifa membresia, Tarifa promocion) {
        tarifas.put(clave("OCASIONAL", "HORA"), porHora);
        tarifas.put(clave("MIEMBRO", "HORA"), membresia);
        tarifas.put(clave("OCASIONAL", "DIA"), porDia);
        tarifas.put(clave("MIEMBRO", "DIA"), porDia);
        tarifas.put(clave("OCASIONAL", "PROMOCION"), promocion);
        tarifas.put(clave("MIEMBRO", "PROMOCION"), promocion);
    }

    public Tarifa para(String tipoCliente, String modalidad) {
        Tarifa tarifa = tarifas.get(clave(tipoCliente, modalidad));
        if (tarifa == null) {
            throw new ReglaNegocioException(
                    "No hay tarifa para el cliente " + tipoCliente + " en modalidad " + modalidad);
        }
        return tarifa;
    }

    private static String clave(String tipoCliente, String modalidad) {
        return tipoCliente + "|" + modalidad;
    }
}
