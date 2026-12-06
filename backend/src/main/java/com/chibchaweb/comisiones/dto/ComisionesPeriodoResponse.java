package com.chibchaweb.comisiones.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** "Consultar comisiones" de un periodo: las pendientes por pagar y las ya pagadas. */
public record ComisionesPeriodoResponse(String periodo, String nombrePeriodo, LocalDate periodoInicio,
                                        LocalDate periodoFin, List<ComisionResponse> comisiones,
                                        int cantidadPendientes, BigDecimal totalPendiente) {
}
