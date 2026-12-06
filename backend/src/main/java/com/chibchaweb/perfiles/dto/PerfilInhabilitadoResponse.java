package com.chibchaweb.perfiles.dto;

import java.time.LocalDateTime;

import com.chibchaweb.perfiles.domain.EstadoPerfil;
import com.chibchaweb.seguridad.domain.EstadoUsuario;

/** Resultado de "Eliminar perfil": el perfil queda inactivo y la cuenta suspendida. */
public record PerfilInhabilitadoResponse(String titular, EstadoPerfil estadoPerfil, EstadoUsuario estadoCuenta,
                                         int sesionesCerradas, LocalDateTime fechaRegistro) {
}
