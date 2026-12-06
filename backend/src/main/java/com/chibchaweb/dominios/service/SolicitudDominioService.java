package com.chibchaweb.dominios.service;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chibchaweb.comun.excepcion.ErrorNegocio;
import com.chibchaweb.comun.excepcion.RecursoNoEncontrado;
import com.chibchaweb.dominios.domain.DominioTramitado;
import com.chibchaweb.dominios.domain.EstadoSolicitud;
import com.chibchaweb.dominios.domain.GeneradorXmlSolicitud;
import com.chibchaweb.dominios.domain.OpcionDominio;
import com.chibchaweb.dominios.domain.RegistradorDominios;
import com.chibchaweb.dominios.domain.SolicitudDominio;
import com.chibchaweb.dominios.domain.SolicitudRegistro;
import com.chibchaweb.dominios.domain.SolicitudTransferencia;
import com.chibchaweb.dominios.domain.Titular;
import com.chibchaweb.dominios.dto.ResumenSolicitudesResponse;
import com.chibchaweb.dominios.dto.SolicitudDetalleResponse;
import com.chibchaweb.dominios.dto.SolicitudRegistroRequest;
import com.chibchaweb.dominios.dto.SolicitudResumenResponse;
import com.chibchaweb.dominios.dto.SolicitudTransferenciaRequest;
import com.chibchaweb.dominios.repository.DominioTramitadoRepository;
import com.chibchaweb.dominios.repository.SolicitudDominioRepository;
import com.chibchaweb.perfiles.domain.PerfilCliente;
import com.chibchaweb.perfiles.domain.PerfilEmpleado;
import com.chibchaweb.perfiles.service.PerfilService;
import com.chibchaweb.seguridad.service.AuditoriaService;

/**
 * Módulo 6 — Gestión de dominios (DOM). El cliente crea solicitudes de
 * registro o transferencia; el empleado las revisa y las envía al
 * registrador externo o las rechaza. Decisión 19: el distribuidor no es
 * actor de este módulo.
 */
@Service
public class SolicitudDominioService {

    private final SolicitudDominioRepository solicitudRepository;
    private final DominioTramitadoRepository dominioTramitadoRepository;
    private final PerfilService perfilService;
    private final GeneradorXmlSolicitud generadorXml;
    private final RegistradorDominios registrador;
    private final AuditoriaService auditoriaService;

    public SolicitudDominioService(SolicitudDominioRepository solicitudRepository,
                                   DominioTramitadoRepository dominioTramitadoRepository, PerfilService perfilService,
                                   GeneradorXmlSolicitud generadorXml, RegistradorDominios registrador,
                                   AuditoriaService auditoriaService) {
        this.solicitudRepository = solicitudRepository;
        this.dominioTramitadoRepository = dominioTramitadoRepository;
        this.perfilService = perfilService;
        this.generadorXml = generadorXml;
        this.registrador = registrador;
        this.auditoriaService = auditoriaService;
    }

    // ------------------------------------------------------------ Cliente

    /** DOM-01 Crear solicitud de registro de dominio. */
    @Transactional
    public SolicitudDetalleResponse solicitarRegistro(Long idUsuario, SolicitudRegistroRequest req) {
        PerfilCliente cliente = perfilService.obtenerPerfilActivo(idUsuario, PerfilCliente.class);
        List<String> opciones = req == null || req.opciones() == null ? List.of()
                : req.opciones().stream().filter(o -> o != null && !o.isBlank()).toList();
        if (opciones.isEmpty()) {
            throw new ErrorNegocio("FORMATO_INVALIDO", "Propón al menos una opción de dominio.",
                    Map.of("campos", Map.of("Opción 1", "Obligatorio")));
        }
        SolicitudRegistro solicitud = new SolicitudRegistro(cliente);
        for (int i = 0; i < opciones.size(); i++) {
            solicitud.agregarOpcion(opciones.get(i), i + 1);
        }
        Map<String, String> enUso = new LinkedHashMap<>();
        for (OpcionDominio opcion : solicitud.getOpciones()) {
            if (dominioTramitadoRepository.existsByNombreDominio(opcion.getNombreDominio())) {
                enUso.put("Opción " + opcion.getPrioridad(), "Ya está registrado en ChibchaWeb");
            }
        }
        if (!enUso.isEmpty()) {
            throw new ErrorNegocio("FORMATO_INVALIDO", "Algunas opciones ya están registradas en ChibchaWeb.",
                    Map.of("campos", enUso));
        }
        solicitudRepository.save(solicitud);
        auditoriaService.registrarAccion(idUsuario, "SOLICITAR_REGISTRO", entidad(solicitud),
                String.join(", ", solicitud.getOpciones().stream().map(OpcionDominio::getNombreDominio).toList()));
        return aDetalle(solicitud, false);
    }

    /** DOM-02 Crear solicitud de transferencia de dominio. */
    @Transactional
    public SolicitudDetalleResponse solicitarTransferencia(Long idUsuario, SolicitudTransferenciaRequest req) {
        PerfilCliente cliente = perfilService.obtenerPerfilActivo(idUsuario, PerfilCliente.class);
        SolicitudTransferencia solicitud = new SolicitudTransferencia(cliente,
                req == null ? null : req.nombreDominio(), req == null ? null : req.codigoAutorizacion());
        if (dominioTramitadoRepository.existsByNombreDominio(solicitud.getNombreDominio())) {
            throw new ErrorNegocio("FORMATO_INVALIDO", "El dominio ya está en ChibchaWeb.",
                    Map.of("campos", Map.of("Nombre del dominio", "Ya está registrado en ChibchaWeb")));
        }
        solicitudRepository.save(solicitud);
        auditoriaService.registrarAccion(idUsuario, "SOLICITAR_TRANSFERENCIA", entidad(solicitud),
                solicitud.getNombreDominio());
        return aDetalle(solicitud, false);
    }

    // ----------------------------------------------------------- Empleado

    /** DOM-03 Visualizar solicitudes de dominio. Sin estado devuelve todas. */
    @Transactional(readOnly = true)
    public List<SolicitudResumenResponse> listarSolicitudes(EstadoSolicitud estado) {
        List<SolicitudDominio> solicitudes = estado == null
                ? solicitudRepository.findAllByOrderByFechaSolicitudDesc()
                : solicitudRepository.findByEstadoOrderByFechaSolicitudDesc(estado);
        return solicitudes.stream().map(this::aResumen).toList();
    }

    /** Cifras del panel del empleado: pendientes por tipo y enviadas este mes. */
    @Transactional(readOnly = true)
    public ResumenSolicitudesResponse resumen() {
        return new ResumenSolicitudesResponse(
                solicitudRepository.countByEstado(EstadoSolicitud.PENDIENTE),
                solicitudRepository.contarRegistros(EstadoSolicitud.PENDIENTE),
                solicitudRepository.contarTransferencias(EstadoSolicitud.PENDIENTE),
                solicitudRepository.countByEstadoAndFechaEnvioGreaterThanEqual(EstadoSolicitud.ENVIADA,
                        LocalDate.now().withDayOfMonth(1).atStartOfDay()));
    }

    /** DOM-04 Consultar solicitud particular. */
    @Transactional(readOnly = true)
    public SolicitudDetalleResponse consultarSolicitud(Long idSolicitud) {
        return aDetalle(buscar(idSolicitud), true);
    }

    /** DOM-05: el empleado registra si una opción de registro está disponible. */
    @Transactional
    public SolicitudDetalleResponse verificarOpcion(Long idSolicitud, Long idUsuario, Long idOpcion,
                                                    Boolean disponible) {
        perfilService.obtenerPerfilActivo(idUsuario, PerfilEmpleado.class);
        if (!(buscar(idSolicitud) instanceof SolicitudRegistro solicitud)) {
            throw new ErrorNegocio("SOLO_REGISTRO", "Las transferencias no tienen opciones por verificar.");
        }
        if (disponible == null) {
            throw new ErrorNegocio("Indica si la opción está disponible.");
        }
        solicitud.verificarOpcion(idOpcion, disponible);
        solicitudRepository.save(solicitud);
        auditoriaService.registrarAccion(idUsuario, "VERIFICAR_OPCION", entidad(solicitud),
                "Opción #" + idOpcion + (disponible ? " disponible" : " no disponible"));
        return aDetalle(solicitud, true);
    }

    /**
     * DOM-05 Aceptar la solicitud, con DOM-07 (generar el XML) y DOM-06
     * (enviarlo al registrador). El dominio queda en el acumulado del cliente.
     */
    @Transactional
    public SolicitudDetalleResponse enviarSolicitud(Long idSolicitud, Long idUsuario) {
        PerfilEmpleado empleado = perfilService.obtenerPerfilActivo(idUsuario, PerfilEmpleado.class);
        SolicitudDominio solicitud = buscar(idSolicitud);
        String dominio = solicitud.dominioATramitar();
        if (solicitud.esPendiente() && dominio != null && dominioTramitadoRepository.existsByNombreDominio(dominio)) {
            throw new ErrorNegocio("DOMINIO_EN_USO",
                    "El dominio " + dominio + " ya está registrado en ChibchaWeb. Rechaza la solicitud.");
        }
        solicitud.enviar(empleado, generadorXml);
        solicitudRepository.save(solicitud);
        registrador.enviar(solicitud.getXmlGenerado());
        dominioTramitadoRepository.save(DominioTramitado.de(solicitud));
        auditoriaService.registrarAccion(idUsuario, "ENVIAR_SOLICITUD", entidad(solicitud),
                solicitud.tipo().getNombre() + " de " + dominio);
        return aDetalle(solicitud, true);
    }

    /** DOM-05 Rechazar la solicitud con un motivo. */
    @Transactional
    public SolicitudDetalleResponse rechazarSolicitud(Long idSolicitud, Long idUsuario, String motivo) {
        PerfilEmpleado empleado = perfilService.obtenerPerfilActivo(idUsuario, PerfilEmpleado.class);
        SolicitudDominio solicitud = buscar(idSolicitud);
        solicitud.rechazar(empleado, motivo);
        solicitudRepository.save(solicitud);
        auditoriaService.registrarAccion(idUsuario, "RECHAZAR_SOLICITUD", entidad(solicitud),
                solicitud.getMotivoRechazo());
        return aDetalle(solicitud, true);
    }

    // -------------------------------------------------------------- Común

    private SolicitudDominio buscar(Long idSolicitud) {
        return solicitudRepository.findById(idSolicitud)
                .orElseThrow(() -> new RecursoNoEncontrado("La solicitud de dominio no existe."));
    }

    private static String entidad(SolicitudDominio solicitud) {
        return "SolicitudDominio#" + solicitud.getIdSolicitud();
    }

    private SolicitudResumenResponse aResumen(SolicitudDominio s) {
        String dominio = s.dominioATramitar();
        int adicionales = 0;
        if (s instanceof SolicitudRegistro r && s.getEstado() != EstadoSolicitud.ENVIADA) {
            dominio = r.getOpciones().isEmpty() ? null : r.getOpciones().get(0).getNombreDominio();
            adicionales = Math.max(0, r.getOpciones().size() - 1);
        }
        return new SolicitudResumenResponse(s.getIdSolicitud(), s.numero(), s.tipo(), s.getEstado(),
                s.getFechaSolicitud(), Titular.de(s.getSolicitante()).nombre(), dominio, adicionales);
    }

    /** paraEmpleado: el empleado ve el código de autorización completo para verificarlo. */
    private SolicitudDetalleResponse aDetalle(SolicitudDominio s, boolean paraEmpleado) {
        Titular titular = Titular.de(s.getSolicitante());
        List<SolicitudDetalleResponse.Opcion> opciones = null;
        String nombreDominio = null;
        String codigo = null;
        if (s instanceof SolicitudRegistro r) {
            opciones = r.getOpciones().stream().map(o -> new SolicitudDetalleResponse.Opcion(o.getIdOpcion(),
                    o.getNombreDominio(), o.getPrioridad(), o.getEstadoVerificacion(), o.isSeleccionada())).toList();
        } else if (s instanceof SolicitudTransferencia t) {
            nombreDominio = t.getNombreDominio();
            codigo = paraEmpleado ? t.getCodigoAutorizacion() : t.codigoEnmascarado();
        }
        return new SolicitudDetalleResponse(s.getIdSolicitud(), s.numero(), s.tipo(), s.getEstado(),
                s.getFechaSolicitud(), titular.nombre(), titular.correo(), opciones, nombreDominio, codigo,
                s.getEstado() == EstadoSolicitud.ENVIADA ? s.dominioATramitar() : null, s.getMotivoRechazo(),
                s.getEmpleadoAtiende() == null ? null : s.getEmpleadoAtiende().getTitular(), s.getFechaAtencion(),
                s.getFechaEnvio(), paraEmpleado ? s.getXmlGenerado() : null);
    }
}
