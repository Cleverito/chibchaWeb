package com.chibchaweb.hosting.dto;

import java.math.BigDecimal;
import java.util.Map;

import com.chibchaweb.hosting.domain.NombrePlan;
import com.chibchaweb.hosting.domain.Periodicidad;

/** Plan con su precio por periodicidad (MENSUAL → 40000, ...). */
public record PlanHostingResponse(Long idPlan, NombrePlan nombre, String descripcion,
                                  Map<Periodicidad, BigDecimal> precios) {
}
