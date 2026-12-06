package com.chibchaweb.comisiones.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Cada línea del resumen "Cheques generados". */
public record ChequeResponse(String folio, String nombreBeneficiario, BigDecimal monto, LocalDate fechaEmision) {
}
