package com.chibchaweb.comisiones.dto;

import java.math.BigDecimal;

/** Tarjeta "Comisiones pendientes" del panel del empleado: el último periodo cerrado. */
public record ResumenComisionesResponse(String periodo, String nombrePeriodo, int distribuidores, BigDecimal total) {
}
