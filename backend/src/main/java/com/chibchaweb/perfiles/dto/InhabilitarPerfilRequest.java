package com.chibchaweb.perfiles.dto;

import jakarta.validation.constraints.Size;

/** GDP-04, GDP-08 y GDP-12. El origen y la referencia solo los pide el perfil de cliente. */
public record InhabilitarPerfilRequest(OrigenBaja origen, @Size(max = 200) String referencia) {
}
