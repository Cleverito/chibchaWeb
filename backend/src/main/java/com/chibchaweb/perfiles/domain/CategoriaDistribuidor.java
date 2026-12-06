package com.chibchaweb.perfiles.domain;

/** BÁSICO: hasta 100 dominios, comisión del 10 %. PREMIUM: más de 100, comisión del 15 %. */
public enum CategoriaDistribuidor {
    BASICO("Básico", 10),
    PREMIUM("Premium", 15);

    /** Dominios a partir de los cuales (sin incluirlo) el distribuidor pasa a Premium. */
    public static final int UMBRAL_PREMIUM = 100;

    private final String nombre;
    private final int porcentajeComision;

    CategoriaDistribuidor(String nombre, int porcentajeComision) {
        this.nombre = nombre;
        this.porcentajeComision = porcentajeComision;
    }

    /** Categoría que corresponde a una cantidad de dominios tramitados. */
    public static CategoriaDistribuidor para(int totalDominios) {
        return totalDominios > UMBRAL_PREMIUM ? PREMIUM : BASICO;
    }

    public String getNombre() {
        return nombre;
    }

    public int getPorcentajeComision() {
        return porcentajeComision;
    }
}
