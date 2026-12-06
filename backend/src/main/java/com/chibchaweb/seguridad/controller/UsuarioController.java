package com.chibchaweb.seguridad.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.chibchaweb.seguridad.domain.RolUsuario;
import com.chibchaweb.seguridad.dto.ModificarUsuarioRequest;
import com.chibchaweb.seguridad.dto.RegistrarUsuarioRequest;
import com.chibchaweb.seguridad.dto.ResumenUsuariosResponse;
import com.chibchaweb.seguridad.dto.UsuarioCreadoResponse;
import com.chibchaweb.seguridad.dto.UsuarioEliminadoResponse;
import com.chibchaweb.seguridad.dto.UsuarioResponse;
import com.chibchaweb.seguridad.service.UsuarioService;

import jakarta.validation.Valid;

/** GDU-01 a GDU-04. Solo para el administrador del sistema (ver SeguridadConfig). */
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public List<UsuarioResponse> listar(@RequestParam(required = false) String texto,
                                        @RequestParam(required = false) RolUsuario rol) {
        return usuarioService.listarUsuarios(texto, rol);
    }

    @GetMapping("/resumen")
    public ResumenUsuariosResponse resumen() {
        return usuarioService.resumen();
    }

    @GetMapping("/{idUsuario}")
    public UsuarioResponse consultar(@PathVariable Long idUsuario) {
        return usuarioService.consultarUsuario(idUsuario);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioCreadoResponse crear(@Valid @RequestBody RegistrarUsuarioRequest solicitud,
                                       @AuthenticationPrincipal Long idAdministrador) {
        return usuarioService.registrarUsuario(solicitud, idAdministrador);
    }

    @PutMapping("/{idUsuario}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void modificar(@PathVariable Long idUsuario, @Valid @RequestBody ModificarUsuarioRequest solicitud,
                          @AuthenticationPrincipal Long idAdministrador) {
        usuarioService.modificarUsuario(idUsuario, solicitud, idAdministrador);
    }

    @DeleteMapping("/{idUsuario}")
    public UsuarioEliminadoResponse eliminar(@PathVariable Long idUsuario,
                                             @AuthenticationPrincipal Long idAdministrador) {
        return usuarioService.eliminarUsuario(idUsuario, idAdministrador);
    }
}
