package com.chibchaweb.perfiles.domain;

/** Tipo de perfil de negocio. Se usa para buscar y filtrar perfiles. */
public enum TipoPerfil {
    CLIENTE("Cliente"),
    DISTRIBUIDOR("Distribuidor"),
    EMPLEADO("Empleado");

    private final String nombre;

    TipoPerfil(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }
}
