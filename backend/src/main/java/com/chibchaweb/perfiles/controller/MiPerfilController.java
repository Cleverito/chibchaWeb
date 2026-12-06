package com.chibchaweb.perfiles.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chibchaweb.perfiles.dto.PerfilClienteRequest;
import com.chibchaweb.perfiles.dto.PerfilDetalleResponse;
import com.chibchaweb.perfiles.service.PerfilClienteService;

import jakarta.validation.Valid;

/**
 * Módulo 1 — Gestión de clientes (GDC). El cliente solo llega a su propio
 * perfil: el idUsuario sale del token y nunca se envía un idPerfil.
 */
@RestController
@RequestMapping("/api/mi-perfil")
public class MiPerfilController {

    private final PerfilClienteService perfilClienteService;

    public MiPerfilController(PerfilClienteService perfilClienteService) {
        this.perfilClienteService = perfilClienteService;
    }

    @GetMapping
    public PerfilDetalleResponse consultarPerfil(@AuthenticationPrincipal Long idUsuario) {
        return perfilClienteService.consultarPerfil(idUsuario);
    }

    @PostMapping
    public PerfilDetalleResponse completarPerfil(@Valid @RequestBody PerfilClienteRequest solicitud,
                                                 @AuthenticationPrincipal Long idUsuario) {
        return perfilClienteService.completarPerfil(idUsuario, solicitud);
    }

    @PutMapping
    public PerfilDetalleResponse modificarPerfil(@Valid @RequestBody PerfilClienteRequest solicitud,
                                                 @AuthenticationPrincipal Long idUsuario) {
        return perfilClienteService.modificarPerfil(idUsuario, solicitud);
    }
}
