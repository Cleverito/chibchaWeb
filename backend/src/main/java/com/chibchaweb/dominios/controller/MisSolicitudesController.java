package com.chibchaweb.dominios.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.chibchaweb.dominios.dto.SolicitudDetalleResponse;
import com.chibchaweb.dominios.dto.SolicitudRegistroRequest;
import com.chibchaweb.dominios.dto.SolicitudTransferenciaRequest;
import com.chibchaweb.dominios.service.SolicitudDominioService;

/** Módulo 6 — Gestión de dominios, vista del cliente (DOM-01 y DOM-02). El perfil sale del token. */
@RestController
@RequestMapping("/api/mis-dominios")
public class MisSolicitudesController {

    private final SolicitudDominioService service;

    public MisSolicitudesController(SolicitudDominioService service) {
        this.service = service;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public SolicitudDetalleResponse solicitarRegistro(@RequestBody SolicitudRegistroRequest req,
                                                      @AuthenticationPrincipal Long idUsuario) {
        return service.solicitarRegistro(idUsuario, req);
    }

    @PostMapping("/transferencia")
    @ResponseStatus(HttpStatus.CREATED)
    public SolicitudDetalleResponse solicitarTransferencia(@RequestBody SolicitudTransferenciaRequest req,
                                                           @AuthenticationPrincipal Long idUsuario) {
        return service.solicitarTransferencia(idUsuario, req);
    }
}
