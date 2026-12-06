package com.chibchaweb.dominios.dto;

import java.time.LocalDateTime;

import com.chibchaweb.dominios.domain.EstadoSolicitud;
import com.chibchaweb.dominios.domain.TipoTramite;

/**
 * Fila del listado de DOM-03. dominio es la primera opción (o la
 * seleccionada) y opcionesAdicionales cuántas más propuso: "tiendacamila.co (+1)".
 */
public record SolicitudResumenResponse(Long idSolicitud, String numero, TipoTramite tipo, EstadoSolicitud estado,
                                       LocalDateTime fechaSolicitud, String nombreSolicitante, String dominio,
                                       int opcionesAdicionales) {
}
