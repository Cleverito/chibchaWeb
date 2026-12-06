package com.chibchaweb.perfiles.domain;

import java.util.Optional;

/** Nivel de atención de un empleado de soporte técnico (los mockups usan tres niveles). */
public enum NivelSoporte {
    NIVEL1("Nivel 1"),
    NIVEL2("Nivel 2"),
    NIVEL3("Nivel 3");

    private final String nombre;

    NivelSoporte(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    /** Nivel al que se escala; vacío en el último nivel (decisión 23). */
    public Optional<NivelSoporte> siguiente() {
        return ordinal() + 1 < values().length ? Optional.of(values()[ordinal() + 1]) : Optional.empty();
    }
}
