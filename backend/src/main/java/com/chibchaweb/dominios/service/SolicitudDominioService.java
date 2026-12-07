package com.chibchaweb.dominios.service;

import java.util.List;

import com.chibchaweb.dominios.domain.EstadoSolicitud;
import com.chibchaweb.dominios.dto.ResumenSolicitudesResponse;
import com.chibchaweb.dominios.dto.SolicitudDetalleResponse;
import com.chibchaweb.dominios.dto.SolicitudRegistroRequest;
import com.chibchaweb.dominios.dto.SolicitudResumenResponse;
import com.chibchaweb.dominios.dto.SolicitudTransferenciaRequest;

/**
 * Módulo 6 — Gestión de dominios (DOM). El cliente crea solicitudes de
 * registro o transferencia; el empleado las revisa y las envía al
 * registrador externo o las rechaza. Decisión 19: el distribuidor no es
 * actor de este módulo.
 */
public interface SolicitudDominioService {

    /** DOM-01 Crear solicitud de registro de dominio. */
    SolicitudDetalleResponse solicitarRegistro(Long idUsuario, SolicitudRegistroRequest req);

    /** DOM-02 Crear solicitud de transferencia de dominio. */
    SolicitudDetalleResponse solicitarTransferencia(Long idUsuario, SolicitudTransferenciaRequest req);

    /** DOM-03 Visualizar solicitudes de dominio. Sin estado devuelve todas. */
    List<SolicitudResumenResponse> listarSolicitudes(EstadoSolicitud estado);

    /** Cifras del panel del empleado: pendientes por tipo y enviadas este mes. */
    ResumenSolicitudesResponse resumen();

    /** DOM-04 Consultar solicitud particular. */
    SolicitudDetalleResponse consultarSolicitud(Long idSolicitud);

    /** DOM-05: el empleado registra si una opción de registro está disponible. */
    SolicitudDetalleResponse verificarOpcion(Long idSolicitud, Long idUsuario, Long idOpcion, Boolean disponible);

    /**
     * DOM-05 Aceptar la solicitud, con DOM-07 (generar el XML) y DOM-06
     * (enviarlo al registrador). El dominio queda en el acumulado del cliente.
     */
    SolicitudDetalleResponse enviarSolicitud(Long idSolicitud, Long idUsuario);

    /** DOM-05 Rechazar la solicitud con un motivo. */
    SolicitudDetalleResponse rechazarSolicitud(Long idSolicitud, Long idUsuario, String motivo);
}
