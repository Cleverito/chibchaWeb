package com.chibchaweb.soporte.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.chibchaweb.perfiles.domain.NivelSoporte;
import com.chibchaweb.soporte.domain.EstadoTicket;

/**
 * Detalle de un ticket (TICK-02 y TICK-04). historial va del más reciente
 * al más antiguo e incluye "Ticket registrado". Para el técnico,
 * puedeAtender dice si el ticket es de su nivel; atendidoPor y
 * fechaUltimaAccion son los de la última acción (modales de las figuras 74 y 76).
 */
public record TicketResponse(Long idTicket, String numero, String asunto, String descripcion, EstadoTicket estado,
                             NivelSoporte nivelActual, LocalDateTime fechaCreacion, LocalDateTime fechaCierre,
                             String cliente, String sitioWeb, List<Evento> historial, boolean puedeAtender,
                             String atendidoPor, LocalDateTime fechaUltimaAccion) {

    /** Una entrada del historial: "Escalado a Nivel 2 · 31 oct 2026, 4:15 p. m. · Soporte Nivel 1". */
    public record Evento(String titulo, String autor, String comentario, LocalDateTime fecha) {
    }
}
