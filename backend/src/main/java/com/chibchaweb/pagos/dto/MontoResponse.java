package com.chibchaweb.pagos.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.chibchaweb.hosting.domain.NombrePlan;
import com.chibchaweb.hosting.domain.Periodicidad;
import com.chibchaweb.perfiles.domain.CategoriaDistribuidor;

/**
 * Lo que muestra la pantalla de pagos (PAG-01 y PAG-03). Las partes de
 * cliente (plan, periodo) o de distribuidor (dominios, tarifa, categoría)
 * van vacías según quién consulta. puedePagar es false cuando no hay nada
 * que cobrar todavía; motivoNoPago explica por qué.
 */
public record MontoResponse(BigDecimal monto, String moneda, String concepto, MedioPagoResponse tarjeta,
                            boolean puedePagar, String motivoNoPago,
                            // Cliente
                            NombrePlan plan, Periodicidad periodicidad, LocalDateTime fechaLimite,
                            LocalDateTime periodoInicio, LocalDateTime periodoFin,
                            // Distribuidor
                            Integer cantidadDominios, BigDecimal costoUnitario, LocalDate tarifaVigenteDesde,
                            CategoriaDistribuidor categoria, Integer porcentajeComision, Integer totalDominios) {
}
