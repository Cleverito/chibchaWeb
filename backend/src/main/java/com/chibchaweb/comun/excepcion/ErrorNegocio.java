package com.chibchaweb.comun.excepcion;

/**
 * Regla de negocio incumplida. El mensaje se muestra tal cual al usuario,
 * por eso debe estar redactado para él (por ejemplo, "La tarjeta está vencida").
 */
public class ErrorNegocio extends RuntimeException {

    public ErrorNegocio(String mensaje) {
        super(mensaje);
    }
}
