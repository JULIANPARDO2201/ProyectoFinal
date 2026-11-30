package com.problemaa.problema.dominio.proxy;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import com.problemaa.problema.dominio.soporte.Franja;

/**
 * Proxy (P7). La consulta al calendario externo es lenta y se repite.
 * Esta clase responde desde caché cuando la misma franja ya se preguntó.
 */
public class CalendarioProxy implements Calendario {

    private final Calendario real;
    private final Map<String, ResultadoCalendario> cache = new ConcurrentHashMap<>();

    public CalendarioProxy(Calendario real) {
        this.real = real;
    }

    @Override
    public ResultadoCalendario consultar(String codigoEspacio, Franja franja) {
        String clave = codigoEspacio + "|" + franja.getFecha() + "|" + franja.getInicio() + "|" + franja.getFin();
        ResultadoCalendario guardado = cache.get(clave);
        if (guardado != null) {
            System.out.println("[Proxy] respuesta desde cache: " + clave);
            return new ResultadoCalendario(guardado.isLibre(), "cache");
        }
        System.out.println("[Proxy] cache miss, consultando externo: " + clave);
        ResultadoCalendario fresco = real.consultar(codigoEspacio, franja);
        cache.put(clave, fresco);
        return fresco;
    }
}
