package com.chibchaweb.pagos.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chibchaweb.pagos.dto.MontoResponse;
import com.chibchaweb.pagos.dto.PagoResponse;
import com.chibchaweb.pagos.service.PagoService;

/**
 * Módulo 5 — Pagos. /hosting es del cliente y /dominios del distribuidor
 * (ver SeguridadConfig). No se envía idPerfil: sale del token.
 */
@RestController
@RequestMapping("/api/pagos")
public class PagoController {

    private final PagoService pagoService;

    public PagoController(PagoService pagoService) {
        this.pagoService = pagoService;
    }

    @GetMapping("/hosting")
    public MontoResponse consultarMontoHosting(@AuthenticationPrincipal Long idUsuario) {
        return pagoService.consultarMontoHosting(idUsuario);
    }

    @PostMapping("/hosting")
    public PagoResponse pagarHosting(@AuthenticationPrincipal Long idUsuario) {
        return pagoService.pagarHosting(idUsuario);
    }

    @GetMapping("/dominios")
    public MontoResponse consultarMontoDominios(@AuthenticationPrincipal Long idUsuario) {
        return pagoService.consultarMontoDominios(idUsuario);
    }

    @PostMapping("/dominios")
    public PagoResponse pagarDominios(@AuthenticationPrincipal Long idUsuario) {
        return pagoService.pagarDominios(idUsuario);
    }
}
