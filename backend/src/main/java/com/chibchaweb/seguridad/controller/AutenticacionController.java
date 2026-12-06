package com.chibchaweb.seguridad.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.chibchaweb.seguridad.dto.LoginRequest;
import com.chibchaweb.seguridad.dto.RestablecerContrasenaRequest;
import com.chibchaweb.seguridad.dto.SesionResponse;
import com.chibchaweb.seguridad.dto.SolicitudRecuperacionRequest;
import com.chibchaweb.seguridad.dto.VerificarCodigoRequest;
import com.chibchaweb.seguridad.service.AutenticacionService;
import com.chibchaweb.seguridad.service.RecuperacionContrasenaService;

import jakarta.validation.Valid;

/** AUTH-02 y AUTH-03. Rutas públicas: no exigen sesión. */
@RestController
@RequestMapping("/api/auth")
public class AutenticacionController {

    private final AutenticacionService autenticacionService;
    private final RecuperacionContrasenaService recuperacionService;

    public AutenticacionController(AutenticacionService autenticacionService,
                                   RecuperacionContrasenaService recuperacionService) {
        this.autenticacionService = autenticacionService;
        this.recuperacionService = recuperacionService;
    }

    @PostMapping("/iniciar-sesion")
    public SesionResponse iniciarSesion(@Valid @RequestBody LoginRequest solicitud) {
        return autenticacionService.iniciarSesion(solicitud);
    }

    @PostMapping("/recuperacion/solicitar")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void solicitarRecuperacion(@Valid @RequestBody SolicitudRecuperacionRequest solicitud) {
        recuperacionService.solicitarRecuperacion(solicitud.correo());
    }

    @PostMapping("/recuperacion/verificar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void verificarCodigo(@Valid @RequestBody VerificarCodigoRequest solicitud) {
        recuperacionService.verificarCodigo(solicitud.correo(), solicitud.codigo());
    }

    @PostMapping("/recuperacion/restablecer")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void restablecerContrasena(@Valid @RequestBody RestablecerContrasenaRequest solicitud) {
        recuperacionService.restablecerContrasena(solicitud.correo(), solicitud.codigo(),
                solicitud.nuevaContrasena());
    }
}
