package com.chibchaweb.perfiles.domain;

/** Nivel de atención de un empleado de soporte técnico. */
public enum NivelSoporte {
    NIVEL1("Nivel 1"),
    NIVEL2("Nivel 2");

    private final String nombre;

    NivelSoporte(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    /** Nivel al que se escala; vacío en el último nivel (decisión 23). */
    public java.util.Optional<NivelSoporte> siguiente() {
        return ordinal() + 1 < values().length
                ? java.util.Optional.of(values()[ordinal() + 1])
                : java.util.Optional.empty();
    }
}
