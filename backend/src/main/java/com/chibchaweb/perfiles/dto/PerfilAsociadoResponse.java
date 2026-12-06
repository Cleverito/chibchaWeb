package com.chibchaweb.perfiles.dto;

import com.chibchaweb.perfiles.domain.EstadoPerfil;
import com.chibchaweb.perfiles.domain.NivelSoporte;
import com.chibchaweb.perfiles.domain.TipoPerfil;

/**
 * Resumen del perfil de negocio de una cuenta, para las pantallas del administrador.
 *
 * @param titular nombre del titular; null mientras el perfil está pendiente
 */
public record PerfilAsociadoResponse(Long idPerfil, TipoPerfil tipo, EstadoPerfil estado, String titular,
                                     String cargo, NivelSoporte nivelSoporte) {
}
