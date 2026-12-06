package com.chibchaweb.pagos.domain;

/**
 * PENDIENTE: guardado antes de llamar a la entidad financiera (decisión 18).
 * APROBADO o FALLIDO: resultado de la entidad; un pago fallido no se reintenta.
 */
public enum EstadoPago {
    PENDIENTE,
    APROBADO,
    FALLIDO
}
