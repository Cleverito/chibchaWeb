package com.chibchaweb.perfiles.dto;

import java.util.List;

/** Panel principal del gestor de perfiles. */
public record ResumenPerfilesResponse(long porCompletar, long activos, long empleadosActivos,
                                      long distribuidoresActivos, long clientesActivos, long modificacionesMes,
                                      List<PerfilResumenResponse> pendientes) {
}
