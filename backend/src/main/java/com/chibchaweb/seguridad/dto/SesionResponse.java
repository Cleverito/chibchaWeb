package com.chibchaweb.seguridad.dto;

import com.chibchaweb.seguridad.domain.RolUsuario;

/**
 * Respuesta de AUTH-02.
 *
 * @param detalleRol texto que acompaña al rol en la barra superior (por ejemplo, "Nivel 2"); puede ser null
 */
public record SesionResponse(String token, RolUsuario rol, Long idUsuario, String nombreMostrado,
                             String detalleRol) {
}
