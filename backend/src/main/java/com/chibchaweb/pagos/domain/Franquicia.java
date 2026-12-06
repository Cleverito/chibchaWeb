package com.chibchaweb.pagos.domain;

/** Franquicias de tarjeta de crédito aceptadas y la cantidad de dígitos de su número. */
public enum Franquicia {
    VISA("Visa", 16),
    MASTERCARD("Mastercard", 16),
    DINERS("Diners", 14);

    private final String nombre;
    private final int digitos;

    Franquicia(String nombre, int digitos) {
        this.nombre = nombre;
        this.digitos = digitos;
    }

    public String getNombre() {
        return nombre;
    }

    public int getDigitos() {
        return digitos;
    }
}
