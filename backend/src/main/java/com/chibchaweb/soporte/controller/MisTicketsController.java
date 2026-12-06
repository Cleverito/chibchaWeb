package com.chibchaweb.soporte.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.chibchaweb.soporte.dto.TicketRequest;
import com.chibchaweb.soporte.dto.TicketResponse;
import com.chibchaweb.soporte.service.TicketService;

/** Módulo 9 — Soporte, vista del cliente (TICK-01 y TICK-02). El perfil sale del token. */
@RestController
@RequestMapping("/api/mis-tickets")
public class MisTicketsController {

    private final TicketService service;

    public MisTicketsController(TicketService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TicketResponse registrar(@RequestBody TicketRequest req, @AuthenticationPrincipal Long idUsuario) {
        return service.registrarTicket(idUsuario, req);
    }

    @GetMapping
    public List<TicketResponse> listar(@AuthenticationPrincipal Long idUsuario) {
        return service.listarTicketsCliente(idUsuario);
    }
}
