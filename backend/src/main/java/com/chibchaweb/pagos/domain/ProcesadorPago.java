package com.chibchaweb.pagos.domain;

import java.math.BigDecimal;

/** Puerto hacia la entidad financiera (patrón Adapter). */
public interface ProcesadorPago {

    /** "Enviar datos para verificación a la entidad" (GDC-04). No cobra nada. */
    ResultadoAutorizacion verificarTarjeta(DatosTarjeta tarjeta);

    /** PAG-02 y PAG-04: cobra el monto a la tarjeta y devuelve el código de autorización o el motivo. */
    ResultadoAutorizacion autorizar(DatosTarjeta tarjeta, BigDecimal monto, String moneda);
}
