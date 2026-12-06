package com.chibchaweb.perfiles.dto;

/** Por qué se elimina el perfil de un cliente (GDP-12). */
public enum OrigenBaja {
    SOLICITUD_CLIENTE("Solicitud del cliente"),
    DECISION_ADMINISTRADOR("Decisión del administrador");

    private final String nombre;

    OrigenBaja(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }
}
