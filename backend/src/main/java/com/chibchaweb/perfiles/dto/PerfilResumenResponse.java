package com.chibchaweb.perfiles.dto;

import java.time.LocalDateTime;

import com.chibchaweb.hosting.domain.NombrePlan;
import com.chibchaweb.hosting.domain.Periodicidad;
import com.chibchaweb.perfiles.domain.CategoriaDistribuidor;
import com.chibchaweb.perfiles.domain.EstadoPerfil;
import com.chibchaweb.perfiles.domain.NivelSoporte;
import com.chibchaweb.perfiles.domain.TipoDocumento;
import com.chibchaweb.perfiles.domain.TipoPerfil;

/**
 * Una fila de las listas de perfiles. nombre es el titular, o el nombre de la
 * cuenta mientras el perfil está pendiente. Los campos de otro tipo van vacíos.
 */
public record PerfilResumenResponse(Long idPerfil, TipoPerfil tipo, EstadoPerfil estado, String nombre,
                                    TipoDocumento tipoDocumento, String numeroDocumento, String correoUsuario,
                                    String correoContacto,
                                    LocalDateTime fechaCreacion, String cargo, NivelSoporte nivelSoporte,
                                    CategoriaDistribuidor categoria, Integer totalDominios, NombrePlan plan,
                                    Periodicidad periodicidad) {
}
