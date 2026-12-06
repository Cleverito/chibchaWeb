package com.chibchaweb.soporte.dto;

import java.util.List;
import java.util.Map;

import com.chibchaweb.perfiles.domain.NivelSoporte;

/** Panel del técnico de soporte (figura 69). */
public record ResumenTicketsResponse(NivelSoporte nivel, long porAtenderEnTuNivel, long sinResolver,
                                     Map<NivelSoporte, Long> sinResolverPorNivel, long resueltosMes,
                                     List<TicketResumenResponse> asignados) {
}
