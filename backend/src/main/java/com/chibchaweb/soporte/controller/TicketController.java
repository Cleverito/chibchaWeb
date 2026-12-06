package com.chibchaweb.soporte.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.chibchaweb.perfiles.domain.NivelSoporte;
import com.chibchaweb.soporte.domain.EstadoTicket;
import com.chibchaweb.soporte.dto.ComentarioRequest;
import com.chibchaweb.soporte.dto.ResumenTicketsResponse;
import com.chibchaweb.soporte.dto.TicketResponse;
import com.chibchaweb.soporte.dto.TicketResumenResponse;
import com.chibchaweb.soporte.service.TicketService;

/** Módulo 9 — Soporte, vista del técnico (TICK-03 a TICK-06). */
@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService service;

    public TicketController(TicketService service) {
        this.service = service;
    }

    /** TICK-03. */
    @GetMapping
    public List<TicketResumenResponse> listar(@RequestParam(required = false) NivelSoporte nivel,
                                              @RequestParam(required = false) EstadoTicket estado,
                                              @AuthenticationPrincipal Long idUsuario) {
        return service.listarTickets(idUsuario, nivel, estado);
    }

    @GetMapping("/resumen")
    public ResumenTicketsResponse resumen(@AuthenticationPrincipal Long idUsuario) {
        return service.resumen(idUsuario);
    }

    /** TICK-04. */
    @GetMapping("/{idTicket}")
    public TicketResponse consultar(@PathVariable Long idTicket, @AuthenticationPrincipal Long idUsuario) {
        return service.consultarTicket(idTicket, idUsuario);
    }

    /** TICK-05: abrir la atención. */
    @PostMapping("/{idTicket}/atender")
    public TicketResponse atender(@PathVariable Long idTicket, @AuthenticationPrincipal Long idUsuario) {
        return service.atenderTicket(idTicket, idUsuario);
    }

    @PostMapping("/{idTicket}/resolver")
    public TicketResponse resolver(@PathVariable Long idTicket, @RequestBody ComentarioRequest req,
                                   @AuthenticationPrincipal Long idUsuario) {
        return service.resolverTicket(idTicket, idUsuario, req.comentario());
    }

    /** TICK-06. */
    @PostMapping("/{idTicket}/escalar")
    public TicketResponse escalar(@PathVariable Long idTicket, @RequestBody ComentarioRequest req,
                                  @AuthenticationPrincipal Long idUsuario) {
        return service.escalarTicket(idTicket, idUsuario, req.comentario());
    }
}
