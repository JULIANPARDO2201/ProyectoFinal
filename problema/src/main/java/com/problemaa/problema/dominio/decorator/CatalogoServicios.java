package com.problemaa.problema.dominio.decorator;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import com.problemaa.problema.dominio.soporte.ReglaNegocioException;

/**
 * Aplica los decoradores pedidos. El mapa llega armado desde la configuración:
 * un servicio nuevo es una clase y una entrada en ese mapa.
 */
public class CatalogoServicios {

    private final Map<String, EnvolvedorServicio> envolvedores;

    public CatalogoServicios(Map<String, EnvolvedorServicio> envolvedores) {
        this.envolvedores = new LinkedHashMap<>(envolvedores);
    }

    public ConceptoPrecio aplicar(ConceptoPrecio base, List<String> nombres) {
        ConceptoPrecio actual = base;
        Set<String> vistos = new HashSet<>();
        if (nombres == null) {
            return actual;
        }
        for (String nombre : nombres) {
            if (nombre == null || nombre.isBlank()) {
                throw new ReglaNegocioException("Hay un servicio adicional vacio");
            }
            String clave = nombre.trim().toLowerCase();
            if (!vistos.add(clave)) {
                throw new ReglaNegocioException("El servicio esta repetido: " + clave);
            }
            EnvolvedorServicio envolvedor = envolvedores.get(clave);
            if (envolvedor == null) {
                throw new ReglaNegocioException(
                        "Servicio adicional no existe: " + clave + ". Disponibles: " + envolvedores.keySet());
            }
            actual = envolvedor.envolver(actual);
        }
        return actual;
    }

    public Set<String> disponibles() {
        return envolvedores.keySet();
    }
}
