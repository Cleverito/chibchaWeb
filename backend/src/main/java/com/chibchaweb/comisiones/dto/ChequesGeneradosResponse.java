package com.chibchaweb.comisiones.dto;

import java.math.BigDecimal;
import java.util.List;

/** Resultado de COM-01: un cheque por distribuidor y el total pagado. */
public record ChequesGeneradosResponse(String periodo, String nombrePeriodo, List<ChequeResponse> cheques,
                                       BigDecimal total) {
}
