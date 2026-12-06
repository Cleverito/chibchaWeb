package com.chibchaweb.dominios.domain;

/** Tipo de solicitud de dominio. */
public enum TipoTramite {
    REGISTRO("Registro"),
    TRANSFERENCIA("Transferencia");

    private final String nombre;

    TipoTramite(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }
}
