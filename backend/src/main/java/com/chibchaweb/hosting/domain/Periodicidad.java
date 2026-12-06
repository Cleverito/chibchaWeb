package com.chibchaweb.hosting.domain;

/** Planes de pago del hosting: mensual, trimestral, semestral o anual. */
public enum Periodicidad {
    MENSUAL(1, "Mensual"),
    TRIMESTRAL(3, "Trimestral"),
    SEMESTRAL(6, "Semestral"),
    ANUAL(12, "Anual");

    private final int meses;
    private final String nombre;

    Periodicidad(int meses, String nombre) {
        this.meses = meses;
        this.nombre = nombre;
    }

    /** Meses que avanza el vencimiento al pagar. */
    public int getMeses() {
        return meses;
    }

    public String getNombre() {
        return nombre;
    }
}
