package com.chibchaweb.perfiles.dto;

import com.chibchaweb.perfiles.domain.TipoDocumento;

import jakarta.validation.constraints.Size;

/**
 * Datos personales que envían los formularios de perfil. El formato de cada
 * campo lo revisa el dominio, que responde con la lista de campos incorrectos.
 * Al modificar, el tipo y el número de documento se ignoran.
 */
public record DatosPerfilRequest(
        @Size(max = 100) String nombres,
        @Size(max = 100) String apellidos,
        TipoDocumento tipoDocumento,
        @Size(max = 30) String numeroDocumento,
        @Size(max = 150) String correoContacto,
        @Size(max = 30) String telefono,
        @Size(max = 60) String pais,
        @Size(max = 60) String departamento,
        @Size(max = 60) String ciudad,
        @Size(max = 15) String codigoPostal,
        @Size(max = 200) String direccion) {
}
