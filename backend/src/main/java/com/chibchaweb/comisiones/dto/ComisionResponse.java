package com.chibchaweb.comisiones.dto;

import java.math.BigDecimal;

import com.chibchaweb.comisiones.domain.EstadoComision;
import com.chibchaweb.perfiles.domain.CategoriaDistribuidor;

/** Fila de la tabla de COM-01: un distribuidor con su comisión del periodo. folio solo si ya se pagó. */
public record ComisionResponse(Long idPerfilDistribuidor, String distribuidor, CategoriaDistribuidor categoria,
                               BigDecimal montoBase, BigDecimal porcentaje, BigDecimal montoComision,
                               EstadoComision estado, String folio) {
}
