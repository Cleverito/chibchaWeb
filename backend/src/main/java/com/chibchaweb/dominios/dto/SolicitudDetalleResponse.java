package com.chibchaweb.dominios.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.chibchaweb.dominios.domain.EstadoSolicitud;
import com.chibchaweb.dominios.domain.EstadoVerificacion;
import com.chibchaweb.dominios.domain.TipoTramite;

/**
 * Detalle de DOM-04 y resultado de DOM-01, DOM-02 y DOM-05.
 * Registro: opciones. Transferencia: nombreDominio y codigoAutorizacion
 * (completo para el empleado, que debe verificarlo; enmascarado para el cliente).
 */
public record SolicitudDetalleResponse(Long idSolicitud, String numero, TipoTramite tipo, EstadoSolicitud estado,
                                       LocalDateTime fechaSolicitud, String nombreSolicitante,
                                       String correoSolicitante, List<Opcion> opciones, String nombreDominio,
                                       String codigoAutorizacion, String dominioEnviado, String motivoRechazo,
                                       String atendidaPor, LocalDateTime fechaAtencion, LocalDateTime fechaEnvio,
                                       String xmlGenerado) {

    public record Opcion(Long idOpcion, String nombreDominio, int prioridad, EstadoVerificacion estadoVerificacion,
                         boolean seleccionada) {
    }
}
