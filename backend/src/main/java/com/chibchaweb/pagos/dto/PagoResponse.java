package com.chibchaweb.pagos.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.chibchaweb.pagos.domain.EstadoPago;
import com.chibchaweb.pagos.domain.Franquicia;

/** Resultado de un pago. La tarjeta va enmascarada ("VISA •••• 4417"). */
public record PagoResponse(Long idPago, EstadoPago estado, BigDecimal monto, String moneda, String tarjeta,
                           Franquicia franquicia, String ultimosDigitos, String codigoAutorizacion,
                           String motivoRechazo, LocalDateTime fecha, LocalDateTime fechaProximoVencimiento,
                           Integer cantidadDominios, BigDecimal saldoPendiente) {
}
