package com.chibchaweb.pagos.dto;

import com.chibchaweb.pagos.domain.Franquicia;

/** Tarjeta sin datos sensibles: franquicia, últimos 4 dígitos y vencimiento "06/28". */
public record MedioPagoResponse(Long idMedioPago, String titular, Franquicia franquicia, String ultimosDigitos,
                                String vencimiento, boolean verificada, boolean activo) {
}
