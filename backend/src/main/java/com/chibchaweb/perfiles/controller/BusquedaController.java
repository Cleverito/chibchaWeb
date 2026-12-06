package com.chibchaweb.perfiles.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.chibchaweb.perfiles.domain.TipoPerfil;
import com.chibchaweb.perfiles.dto.PerfilDetalleResponse;
import com.chibchaweb.perfiles.dto.PerfilResumenResponse;
import com.chibchaweb.perfiles.service.PerfilService;

/** Módulo 3 — Consultas y búsquedas (CONS). Solo para el empleado; todo es de solo lectura. */
@RestController
@RequestMapping("/api/busquedas")
public class BusquedaController {

    private final PerfilService perfilService;

    public BusquedaController(PerfilService perfilService) {
        this.perfilService = perfilService;
    }

    /** CONS-01, CONS-02 y CONS-03. */
    @GetMapping
    public List<PerfilResumenResponse> buscarPerfiles(@RequestParam(required = false) TipoPerfil tipo,
                                                      @RequestParam(required = false) String criterio) {
        return perfilService.buscarPerfiles(tipo, criterio);
    }

    /** CONS-04. */
    @GetMapping("/{idPerfil}")
    public PerfilDetalleResponse consultarDetalle(@PathVariable Long idPerfil) {
        return perfilService.consultarDetalleBusqueda(idPerfil);
    }
}
