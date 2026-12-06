package com.chibchaweb.seguridad.dto;

import java.time.LocalDateTime;

/** Lo que muestra el modal "Usuario eliminado" de GDU-04. */
public record UsuarioEliminadoResponse(String correo, int sesionesInvalidadas, LocalDateTime fechaRegistro) {
}
