package com.chibchaweb.comisiones.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.chibchaweb.comisiones.dto.ChequesGeneradosResponse;
import com.chibchaweb.comisiones.dto.ComisionesPeriodoResponse;
import com.chibchaweb.comisiones.dto.ResumenComisionesResponse;
import com.chibchaweb.comisiones.service.ComisionService;

/** Módulo 7 — Comisiones (COM-01 y COM-02). Solo para el empleado; el periodo va como "2026-10". */
@RestController
@RequestMapping("/api/comisiones")
public class ComisionController {

    private final ComisionService service;

    public ComisionController(ComisionService service) {
        this.service = service;
    }

    @GetMapping
    public ComisionesPeriodoResponse consultar(@RequestParam(required = false) String periodo) {
        return service.consultarComisiones(periodo);
    }

    @GetMapping("/resumen")
    public ResumenComisionesResponse resumen() {
        return service.resumen();
    }

    /** COM-01. */
    @PostMapping("/cheques")
    public ChequesGeneradosResponse generarCheques(@RequestParam(required = false) String periodo,
                                                   @AuthenticationPrincipal Long idUsuario) {
        return service.generarChequesPeriodo(periodo, idUsuario);
    }
}
