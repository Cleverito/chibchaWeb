package com.chibchaweb.pagos.domain;

/**
 * Puerto hacia la entidad financiera (patrón Adapter). Paso 2 usa solo la
 * verificación de la tarjeta; el cobro (autorizar) llega con los pagos.
 */
public interface ProcesadorPago {

    /** "Enviar datos para verificación a la entidad" (GDC-04). No cobra nada. */
    ResultadoAutorizacion verificarTarjeta(DatosTarjeta tarjeta);
}
