package com.chibchaweb.hosting.domain;

/** Planes de hosting que ofrece ChibchaWeb. */
public enum NombrePlan {
    PLATA("Plata"),
    ORO("Oro"),
    PLATINO("Platino");

    private final String nombre;

    NombrePlan(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }
}
