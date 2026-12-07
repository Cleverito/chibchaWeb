package com.chibchaweb.soporte.service;

import java.util.List;

import com.chibchaweb.perfiles.domain.NivelSoporte;
import com.chibchaweb.soporte.domain.EstadoTicket;
import com.chibchaweb.soporte.dto.ResumenTicketsResponse;
import com.chibchaweb.soporte.dto.TicketRequest;
import com.chibchaweb.soporte.dto.TicketResponse;
import com.chibchaweb.soporte.dto.TicketResumenResponse;

/**
 * Módulo 9 — Soporte técnico (TICK). El cliente registra tickets y consulta
 * su seguimiento; el técnico de soporte ve todos los tickets y atiende,
 * resuelve o escala los de su nivel.
 */
public interface TicketService {

    /** TICK-01 Registrar ticket. */
    TicketResponse registrarTicket(Long idUsuario, TicketRequest req);

    /** TICK-02 Consultar estado de tickets propios, con su seguimiento. */
    List<TicketResponse> listarTicketsCliente(Long idUsuario);

    /** TICK-03 Visualizar tickets. Sin nivel ni estado devuelve todos. */
    List<TicketResumenResponse> listarTickets(Long idUsuario, NivelSoporte nivel, EstadoTicket estado);

    /** Panel del técnico: tickets de su nivel por atender, sin resolver por nivel y resueltos del mes. */
    ResumenTicketsResponse resumen(Long idUsuario);

    /** TICK-04 Consultar ticket particular. */
    TicketResponse consultarTicket(Long idTicket, Long idUsuario);

    /** TICK-05 "Mostrar interfaz de atención": el ticket pasa a EN_ATENCION. */
    TicketResponse atenderTicket(Long idTicket, Long idUsuario);

    /** TICK-05 Resolver el ticket con la solución para el cliente. */
    TicketResponse resolverTicket(Long idTicket, Long idUsuario, String solucion);

    /** TICK-06 Escalar al siguiente nivel (en el último nivel responde con un error, decisión 23). */
    TicketResponse escalarTicket(Long idTicket, Long idUsuario, String diagnostico);
}
