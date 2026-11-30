package com.problemaa.problema.dominio.adapter;

import com.problemaa.problema.dominio.facade.NodoCowork;
import com.problemaa.problema.dominio.soporte.ReglaNegocioException;

/**
 * Adapter (P5). Convierte la solicitud de NodoCowork al formato de PasarelaLegacy
 * y traduce la respuesta de texto a un ResultadoPago.
 */
public class AdaptadorPasarela implements PasarelaPago {

    private final PasarelaLegacy legacy;

    public AdaptadorPasarela(PasarelaLegacy legacy) {
        this.legacy = legacy;
    }

    @Override
    public ResultadoPago cobrar(SolicitudPago solicitud) {
        String medio = solicitud.getMedio() == null ? "" : solicitud.getMedio().trim().toUpperCase();
        String codigoMedio = traducirMedio(medio);
        long centavos = solicitud.getMontoPesos() * 100L;
        String referencia = solicitud.getReferenciaCliente();
        System.out.println("[Adaptador] pesos " + solicitud.getMontoPesos()
                + " -> centavos " + centavos + ", medio " + medio + " -> " + codigoMedio);
        String crudo = legacy.ejecutar(referencia, centavos, codigoMedio);
        if (crudo != null && crudo.startsWith("APROBADO")) {
            return new ResultadoPago(true, referencia, crudo);
        }
        return new ResultadoPago(false, referencia, crudo == null ? "RECHAZADO" : crudo);
    }

    private String traducirMedio(String medio) {
        if ("TARJETA".equals(medio)) {
            return "TC";
        }
        if ("EFECTIVO".equals(medio)) {
            return "EF";
        }
        throw new ReglaNegocioException("Medio de pago no soportado: " + medio + ". Use TARJETA o EFECTIVO");
    }
}
