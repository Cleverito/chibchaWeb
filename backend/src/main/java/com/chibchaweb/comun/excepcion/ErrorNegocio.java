package com.chibchaweb.comun.excepcion;

import java.util.Map;

/**
 * Regla de negocio incumplida. El mensaje se muestra tal cual al usuario,
 * por eso debe estar redactado para él (por ejemplo, "La tarjeta está vencida").
 *
 * <p>El {@code codigo} le dice al frontend qué modal mostrar (por ejemplo,
 * CUENTA_BLOQUEADA) y {@code datos} lleva valores para ese modal (por ejemplo,
 * los segundos que faltan para desbloquear).
 */
public class ErrorNegocio extends RuntimeException {

    private final String codigo;
    private final Map<String, Object> datos;

    public ErrorNegocio(String mensaje) {
        this("REGLA_NEGOCIO", mensaje, Map.of());
    }

    public ErrorNegocio(String codigo, String mensaje) {
        this(codigo, mensaje, Map.of());
    }

    public ErrorNegocio(String codigo, String mensaje, Map<String, Object> datos) {
        super(mensaje);
        this.codigo = codigo;
        this.datos = Map.copyOf(datos);
    }

    public String getCodigo() {
        return codigo;
    }

    public Map<String, Object> getDatos() {
        return datos;
    }
}
