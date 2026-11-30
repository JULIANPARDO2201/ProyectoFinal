package com.problemaa.problema.dominio.factorymethod;

/**
 * Producto del Factory Method (P2). Cada tipo concreto define su capacidad,
 * su tarifa y sus reglas. El resto del sistema solo conoce esta abstracción.
 */
public abstract class Espacio {

    private final String codigo;
    private final String nombre;

    protected Espacio(String codigo, String nombre) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El codigo del espacio es obligatorio");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del espacio es obligatorio");
        }
        this.codigo = codigo;
        this.nombre = nombre;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public abstract String getTipo();

    public abstract int getCapacidad();

    public abstract int getTarifaHora();

    public abstract int getTarifaDia();

    public abstract int getDuracionMinimaMinutos();

    public abstract boolean admiteReservaPorDia();

    /** Mínimo de asistentes cuando quien reserva no tiene membresía. */
    public int minimoAsistentesOcasional() {
        return 1;
    }
}
