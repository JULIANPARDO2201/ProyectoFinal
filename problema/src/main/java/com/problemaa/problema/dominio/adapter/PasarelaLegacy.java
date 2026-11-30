package com.problemaa.problema.dominio.adapter;

/**
 * Pasarela ajena. Su formato no es el nuestro: cobra en centavos, usa códigos
 * de medio ("TC", "EF") y responde un texto "APROBADO|..." o "RECHAZADO".
 * No se modifica: el Adaptador la traduce.
 *
 * Para probar un rechazo desde Postman, envíe la referencia "FALLA" o una que termine en "000".
 */
public class PasarelaLegacy {

    public String ejecutar(String referencia, long centavos, String medioCodigo) {
        System.out.println("[Pasarela externa] cobro ref=" + referencia
                + " centavos=" + centavos + " medio=" + medioCodigo);
        if (referencia == null || referencia.isBlank()
                || referencia.endsWith("000") || "FALLA".equalsIgnoreCase(referencia)) {
            return "RECHAZADO";
        }
        return "APROBADO|" + referencia;
    }
}
