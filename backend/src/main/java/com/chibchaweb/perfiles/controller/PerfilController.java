package com.chibchaweb.perfiles.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.chibchaweb.perfiles.domain.TipoPerfil;
import com.chibchaweb.perfiles.dto.InhabilitarPerfilRequest;
import com.chibchaweb.perfiles.dto.PerfilClienteRequest;
import com.chibchaweb.perfiles.dto.PerfilDetalleResponse;
import com.chibchaweb.perfiles.dto.PerfilDistribuidorRequest;
import com.chibchaweb.perfiles.dto.PerfilEmpleadoRequest;
import com.chibchaweb.perfiles.dto.PerfilInhabilitadoResponse;
import com.chibchaweb.perfiles.dto.PerfilResumenResponse;
import com.chibchaweb.perfiles.dto.ResumenPerfilesResponse;
import com.chibchaweb.perfiles.service.PerfilService;

import jakarta.validation.Valid;

/** Módulo 4 — Gestión de perfiles de negocio (GDP). Solo para el gestor de perfiles. */
@RestController
@RequestMapping("/api/perfiles")
public class PerfilController {

    private final PerfilService perfilService;

    public PerfilController(PerfilService perfilService) {
        this.perfilService = perfilService;
    }

    @GetMapping("/resumen")
    public ResumenPerfilesResponse resumen() {
        return perfilService.resumenGestor();
    }

    @GetMapping
    public List<PerfilResumenResponse> listarPerfiles(@RequestParam(required = false) TipoPerfil tipo,
                                                      @RequestParam(required = false) String texto) {
        return perfilService.listarPerfiles(tipo, texto);
    }

    @GetMapping("/{idPerfil}")
    public PerfilDetalleResponse consultarPerfil(@PathVariable Long idPerfil) {
        return perfilService.consultarPerfil(idPerfil);
    }

    @PostMapping("/{idPerfil}/empleado")
    public PerfilDetalleResponse completarPerfilEmpleado(@PathVariable Long idPerfil,
                                                         @Valid @RequestBody PerfilEmpleadoRequest solicitud,
                                                         @AuthenticationPrincipal Long idGestor) {
        return perfilService.completarPerfilEmpleado(idPerfil, solicitud, idGestor);
    }

    @PutMapping("/{idPerfil}/empleado")
    public PerfilDetalleResponse modificarPerfilEmpleado(@PathVariable Long idPerfil,
                                                         @Valid @RequestBody PerfilEmpleadoRequest solicitud,
                                                         @AuthenticationPrincipal Long idGestor) {
        return perfilService.modificarPerfilEmpleado(idPerfil, solicitud, idGestor);
    }

    @PostMapping("/{idPerfil}/distribuidor")
    public PerfilDetalleResponse completarPerfilDistribuidor(@PathVariable Long idPerfil,
                                                             @Valid @RequestBody PerfilDistribuidorRequest solicitud,
                                                             @AuthenticationPrincipal Long idGestor) {
        return perfilService.completarPerfilDistribuidor(idPerfil, solicitud, idGestor);
    }

    @PutMapping("/{idPerfil}/distribuidor")
    public PerfilDetalleResponse modificarPerfilDistribuidor(@PathVariable Long idPerfil,
                                                             @Valid @RequestBody PerfilDistribuidorRequest solicitud,
                                                             @AuthenticationPrincipal Long idGestor) {
        return perfilService.modificarPerfilDistribuidor(idPerfil, solicitud, idGestor);
    }

    @PostMapping("/{idPerfil}/cliente")
    public PerfilDetalleResponse completarPerfilCliente(@PathVariable Long idPerfil,
                                                        @Valid @RequestBody PerfilClienteRequest solicitud,
                                                        @AuthenticationPrincipal Long idGestor) {
        return perfilService.completarPerfilCliente(idPerfil, solicitud, idGestor);
    }

    @PutMapping("/{idPerfil}/cliente")
    public PerfilDetalleResponse modificarPerfilCliente(@PathVariable Long idPerfil,
                                                        @Valid @RequestBody PerfilClienteRequest solicitud,
                                                        @AuthenticationPrincipal Long idGestor) {
        return perfilService.modificarPerfilCliente(idPerfil, solicitud, idGestor);
    }

    /** "Eliminar perfil": lo inhabilita y suspende la cuenta (decisión 13). */
    @PostMapping("/{idPerfil}/inhabilitar")
    public PerfilInhabilitadoResponse inhabilitarPerfil(@PathVariable Long idPerfil,
                                                        @Valid @RequestBody(required = false) InhabilitarPerfilRequest solicitud,
                                                        @AuthenticationPrincipal Long idGestor) {
        return perfilService.inhabilitarPerfil(idPerfil, solicitud, idGestor);
    }
}
