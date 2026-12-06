package com.chibchaweb.hosting.domain;

/** Sistema operativo del servidor donde se aloja el sitio web. */
public enum Plataforma {
    WINDOWS("Windows"),
    UNIX("Unix");

    private final String nombre;

    Plataforma(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }
}
