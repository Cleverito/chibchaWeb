package com.chibchaweb.soporte.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chibchaweb.comun.excepcion.RecursoNoEncontrado;
import com.chibchaweb.hosting.service.SitioWebService;
import com.chibchaweb.perfiles.domain.NivelSoporte;
import com.chibchaweb.perfiles.domain.PerfilCliente;
import com.chibchaweb.perfiles.domain.PerfilEmpleado;
import com.chibchaweb.perfiles.service.PerfilService;
import com.chibchaweb.seguridad.service.AuditoriaService;
import com.chibchaweb.soporte.domain.EstadoTicket;
import com.chibchaweb.soporte.domain.SeguimientoTicket;
import com.chibchaweb.soporte.domain.Ticket;
import com.chibchaweb.soporte.dto.ResumenTicketsResponse;
import com.chibchaweb.soporte.dto.TicketRequest;
import com.chibchaweb.soporte.dto.TicketResponse;
import com.chibchaweb.soporte.dto.TicketResumenResponse;
import com.chibchaweb.soporte.repository.TicketRepository;

/**
 * Módulo 9 — Soporte técnico (TICK). El cliente registra tickets y consulta
 * su seguimiento; el técnico de soporte ve todos los tickets y atiende,
 * resuelve o escala los de su nivel.
 */
@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final PerfilService perfilService;
    private final SitioWebService sitioWebService;
    private final AuditoriaService auditoriaService;

    public TicketService(TicketRepository ticketRepository, PerfilService perfilService,
                         SitioWebService sitioWebService, AuditoriaService auditoriaService) {
        this.ticketRepository = ticketRepository;
        this.perfilService = perfilService;
        this.sitioWebService = sitioWebService;
        this.auditoriaService = auditoriaService;
    }

    // ------------------------------------------------------------ Cliente

    /** TICK-01 Registrar ticket. */
    @Transactional
    public TicketResponse registrarTicket(Long idUsuario, TicketRequest req) {
        PerfilCliente cliente = perfilService.obtenerPerfilActivo(idUsuario, PerfilCliente.class);
        Ticket ticket = new Ticket(cliente, sitioWebService.obtenerSitio(req == null ? null : req.idSitio()),
                req == null ? null : req.asunto(), req == null ? null : req.descripcion());
        ticketRepository.save(ticket);
        auditoriaService.registrarAccion(idUsuario, "REGISTRAR_TICKET", entidad(ticket), ticket.getAsunto());
        return aDetalle(ticket, null);
    }

    /** TICK-02 Consultar estado de tickets propios, con su seguimiento. */
    @Transactional(readOnly = true)
    public List<TicketResponse> listarTicketsCliente(Long idUsuario) {
        Long idCliente = perfilService.obtenerIdPerfil(idUsuario);
        return ticketRepository.buscarPorCliente(idCliente).stream().map(t -> aDetalle(t, null)).toList();
    }

    // ---------------------------------------------------- Soporte técnico

    /** TICK-03 Visualizar tickets. Sin nivel ni estado devuelve todos. */
    @Transactional(readOnly = true)
    public List<TicketResumenResponse> listarTickets(Long idUsuario, NivelSoporte nivel, EstadoTicket estado) {
        PerfilEmpleado tecnico = perfilService.obtenerPerfilActivo(idUsuario, PerfilEmpleado.class);
        return ticketRepository.findAllByOrderByFechaCreacionDesc().stream()
                .filter(t -> nivel == null || t.getNivelActual() == nivel)
                .filter(t -> estado == null || t.getEstado() == estado)
                .map(t -> aResumen(t, tecnico))
                .toList();
    }

    /** Panel del técnico: tickets de su nivel por atender, sin resolver por nivel y resueltos del mes. */
    @Transactional(readOnly = true)
    public ResumenTicketsResponse resumen(Long idUsuario) {
        PerfilEmpleado tecnico = perfilService.obtenerPerfilActivo(idUsuario, PerfilEmpleado.class);
        Map<NivelSoporte, Long> porNivel = new EnumMap<>(NivelSoporte.class);
        for (NivelSoporte n : NivelSoporte.values()) {
            porNivel.put(n, 0L);
        }
        List<TicketResumenResponse> asignados = new ArrayList<>();
        for (Ticket t : ticketRepository.findAllByOrderByFechaCreacionDesc()) {
            if (t.getEstado() == EstadoTicket.RESUELTO) {
                continue;
            }
            porNivel.merge(t.getNivelActual(), 1L, Long::sum);
            if (t.puedeAtender(tecnico)) {
                asignados.add(aResumen(t, tecnico));
            }
        }
        long sinResolver = porNivel.values().stream().mapToLong(Long::longValue).sum();
        long resueltosMes = ticketRepository.countByEstadoAndFechaCierreGreaterThanEqual(EstadoTicket.RESUELTO,
                LocalDate.now().withDayOfMonth(1).atStartOfDay());
        return new ResumenTicketsResponse(tecnico.getNivelSoporte(), asignados.size(), sinResolver, porNivel,
                resueltosMes, asignados);
    }

    /** TICK-04 Consultar ticket particular. */
    @Transactional(readOnly = true)
    public TicketResponse consultarTicket(Long idTicket, Long idUsuario) {
        PerfilEmpleado tecnico = perfilService.obtenerPerfilActivo(idUsuario, PerfilEmpleado.class);
        return aDetalle(buscar(idTicket), tecnico);
    }

    /** TICK-05 "Mostrar interfaz de atención": el ticket pasa a EN_ATENCION. */
    @Transactional
    public TicketResponse atenderTicket(Long idTicket, Long idUsuario) {
        PerfilEmpleado tecnico = perfilService.obtenerPerfilActivo(idUsuario, PerfilEmpleado.class);
        Ticket ticket = buscar(idTicket);
        EstadoTicket antes = ticket.getEstado();
        ticket.atender(tecnico);
        ticketRepository.save(ticket);
        if (antes != ticket.getEstado()) {
            auditoriaService.registrarAccion(idUsuario, "ATENDER_TICKET", entidad(ticket),
                    ticket.getNivelActual().getNombre());
        }
        return aDetalle(ticket, tecnico);
    }

    /** TICK-05 Resolver el ticket con la solución para el cliente. */
    @Transactional
    public TicketResponse resolverTicket(Long idTicket, Long idUsuario, String solucion) {
        PerfilEmpleado tecnico = perfilService.obtenerPerfilActivo(idUsuario, PerfilEmpleado.class);
        Ticket ticket = buscar(idTicket);
        ticket.resolver(tecnico, solucion);
        ticketRepository.save(ticket);
        auditoriaService.registrarAccion(idUsuario, "RESOLVER_TICKET", entidad(ticket),
                "Resuelto en " + ticket.getNivelActual().getNombre());
        return aDetalle(ticket, tecnico);
    }

    /** TICK-06 Escalar al siguiente nivel (en el último nivel responde con un error, decisión 23). */
    @Transactional
    public TicketResponse escalarTicket(Long idTicket, Long idUsuario, String diagnostico) {
        PerfilEmpleado tecnico = perfilService.obtenerPerfilActivo(idUsuario, PerfilEmpleado.class);
        Ticket ticket = buscar(idTicket);
        NivelSoporte origen = ticket.getNivelActual();
        ticket.escalar(tecnico, diagnostico);
        ticketRepository.save(ticket);
        auditoriaService.registrarAccion(idUsuario, "ESCALAR_TICKET", entidad(ticket),
                origen.getNombre() + " → " + ticket.getNivelActual().getNombre());
        return aDetalle(ticket, tecnico);
    }

    // -------------------------------------------------------------- Común

    private Ticket buscar(Long idTicket) {
        return ticketRepository.findById(idTicket)
                .orElseThrow(() -> new RecursoNoEncontrado("El ticket no existe."));
    }

    private static String entidad(Ticket ticket) {
        return "Ticket#" + ticket.getIdTicket();
    }

    private static String sitio(Ticket t) {
        return t.getSitio() == null ? null : t.getSitio().getNombreDominio();
    }

    private TicketResumenResponse aResumen(Ticket t, PerfilEmpleado tecnico) {
        return new TicketResumenResponse(t.getIdTicket(), t.numero(), t.getAsunto(), t.getCliente().getTitular(),
                sitio(t), t.getFechaCreacion(), t.getNivelActual(), t.getEstado(),
                tecnico != null && t.puedeAtender(tecnico));
    }

    /** tecnico es null cuando el detalle es para el cliente: no ve nombres de los técnicos. */
    private TicketResponse aDetalle(Ticket t, PerfilEmpleado tecnico) {
        List<TicketResponse.Evento> historial = new ArrayList<>();
        for (SeguimientoTicket s : t.getSeguimientos()) {
            String titulo = switch (s.getTipoAccion()) {
                case ATENCION -> "En atención";
                case RESOLUCION -> "Resuelto";
                case ESCALAMIENTO -> "Escalado a " + s.getNivel().siguiente().map(NivelSoporte::getNombre).orElse("");
            };
            historial.add(0, new TicketResponse.Evento(titulo, "Soporte " + s.getNivel().getNombre(),
                    s.getComentario(), s.getFechaHora()));
        }
        historial.add(new TicketResponse.Evento("Ticket registrado", null,
                "Asignado al Nivel 1 de soporte técnico.", t.getFechaCreacion()));
        List<SeguimientoTicket> seguimientos = t.getSeguimientos();
        SeguimientoTicket ultimo = seguimientos.isEmpty() ? null : seguimientos.get(seguimientos.size() - 1);
        String atendidoPor = tecnico == null || ultimo == null ? null
                : ultimo.getEmpleado().getUsuario().getNombreMostrado() + " · " + ultimo.getNivel().getNombre();
        return new TicketResponse(t.getIdTicket(), t.numero(), t.getAsunto(), t.getDescripcion(), t.getEstado(),
                t.getNivelActual(), t.getFechaCreacion(), t.getFechaCierre(), t.getCliente().getTitular(), sitio(t),
                historial, tecnico != null && t.puedeAtender(tecnico), atendidoPor,
                ultimo == null ? null : ultimo.getFechaHora());
    }
}
