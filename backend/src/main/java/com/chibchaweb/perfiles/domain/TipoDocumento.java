package com.chibchaweb.perfiles.domain;

/** Tipos de documento de identidad. El NIT lo usan los distribuidores. */
public enum TipoDocumento {
    CC("Cédula de ciudadanía", "C.C."),
    CE("Cédula de extranjería", "C.E."),
    PASAPORTE("Pasaporte", "Pas."),
    NIT("NIT", "NIT");

    private final String nombre;
    private final String abreviatura;

    TipoDocumento(String nombre, String abreviatura) {
        this.nombre = nombre;
        this.abreviatura = abreviatura;
    }

    public String getNombre() {
        return nombre;
    }

    public String getAbreviatura() {
        return abreviatura;
    }
}
