package com.chibchaweb.seguridad.dto;

import com.chibchaweb.seguridad.domain.RolUsuario;

/** Lo que muestra el modal "Usuario creado" de GDU-01. */
public record UsuarioCreadoResponse(Long idUsuario, String correo, RolUsuario rol) {
}
