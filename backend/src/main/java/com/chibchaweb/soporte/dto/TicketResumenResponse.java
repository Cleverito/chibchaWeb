package com.chibchaweb.soporte.dto;

import java.time.LocalDateTime;

import com.chibchaweb.perfiles.domain.NivelSoporte;
import com.chibchaweb.soporte.domain.EstadoTicket;

/** Fila del listado de tickets (TICK-03). asignadoATuNivel resalta la fila (figura 70). */
public record TicketResumenResponse(Long idTicket, String numero, String asunto, String cliente, String sitioWeb,
                                    LocalDateTime fechaCreacion, NivelSoporte nivelActual, EstadoTicket estado,
                                    boolean asignadoATuNivel) {
}
