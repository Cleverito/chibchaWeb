package com.chibchaweb.seguridad.dto;

import java.time.LocalDateTime;

import com.chibchaweb.perfiles.dto.PerfilAsociadoResponse;
import com.chibchaweb.seguridad.domain.EstadoUsuario;
import com.chibchaweb.seguridad.domain.RolUsuario;

/**
 * Datos de una cuenta para el administrador (GDU-02, GDU-03). Nunca incluye la contraseña.
 *
 * @param perfil perfil de negocio asociado; null si la cuenta no tiene perfil
 */
public record UsuarioResponse(Long idUsuario, String correo, String nombreMostrado, RolUsuario rol,
                              EstadoUsuario estado, LocalDateTime fechaCreacion, LocalDateTime ultimoAcceso,
                              LocalDateTime fechaCambioContrasena, int sesionesAbiertas,
                              PerfilAsociadoResponse perfil) {
}
