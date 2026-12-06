package com.chibchaweb.dominios.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.chibchaweb.dominios.domain.EstadoSolicitud;
import com.chibchaweb.dominios.dto.RechazarSolicitudRequest;
import com.chibchaweb.dominios.dto.ResumenSolicitudesResponse;
import com.chibchaweb.dominios.dto.SolicitudDetalleResponse;
import com.chibchaweb.dominios.dto.SolicitudResumenResponse;
import com.chibchaweb.dominios.dto.VerificarOpcionRequest;
import com.chibchaweb.dominios.service.SolicitudDominioService;

/** Módulo 6 — Gestión de dominios, vista del empleado (DOM-03 a DOM-07). */
@RestController
@RequestMapping("/api/solicitudes-dominio")
public class SolicitudDominioController {

    private final SolicitudDominioService service;

    public SolicitudDominioController(SolicitudDominioService service) {
        this.service = service;
    }

    /** DOM-03. */
    @GetMapping
    public List<SolicitudResumenResponse> listar(@RequestParam(required = false) EstadoSolicitud estado) {
        return service.listarSolicitudes(estado);
    }

    @GetMapping("/resumen")
    public ResumenSolicitudesResponse resumen() {
        return service.resumen();
    }

    /** DOM-04. */
    @GetMapping("/{idSolicitud}")
    public SolicitudDetalleResponse consultar(@PathVariable Long idSolicitud) {
        return service.consultarSolicitud(idSolicitud);
    }

    /** DOM-05: verificación de una opción de registro. */
    @PostMapping("/{idSolicitud}/opciones/{idOpcion}/verificacion")
    public SolicitudDetalleResponse verificarOpcion(@PathVariable Long idSolicitud, @PathVariable Long idOpcion,
                                                    @RequestBody VerificarOpcionRequest req,
                                                    @AuthenticationPrincipal Long idUsuario) {
        return service.verificarOpcion(idSolicitud, idUsuario, idOpcion, req.disponible());
    }

    /** DOM-05, DOM-06 y DOM-07: aceptar y enviar al registrador. */
    @PostMapping("/{idSolicitud}/enviar")
    @ResponseStatus(HttpStatus.OK)
    public SolicitudDetalleResponse enviar(@PathVariable Long idSolicitud, @AuthenticationPrincipal Long idUsuario) {
        return service.enviarSolicitud(idSolicitud, idUsuario);
    }

    /** DOM-05: rechazar con motivo. */
    @PostMapping("/{idSolicitud}/rechazar")
    public SolicitudDetalleResponse rechazar(@PathVariable Long idSolicitud, @RequestBody RechazarSolicitudRequest req,
                                             @AuthenticationPrincipal Long idUsuario) {
        return service.rechazarSolicitud(idSolicitud, idUsuario, req.motivo());
    }
}
