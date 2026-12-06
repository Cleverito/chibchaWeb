package com.chibchaweb.dominios.domain;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

import com.chibchaweb.comun.excepcion.ErrorNegocio;
import com.chibchaweb.hosting.domain.SitioWeb;
import com.chibchaweb.perfiles.domain.Perfil;
import com.chibchaweb.perfiles.domain.PerfilEmpleado;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Solicitud de un cliente para registrar un dominio nuevo o transferir uno
 * que ya tiene. Las dos se atienden igual (enviar o rechazar); cada tipo
 * dice qué dominio se tramita y cuándo está lista para enviarse.
 */
@Entity
@Table(name = "solicitud_dominio")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_tramite", discriminatorType = DiscriminatorType.STRING, length = 15)
public abstract class SolicitudDominio {

    static final int MAX_MOTIVO = 300;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_solicitud")
    private Long idSolicitud;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_solicitante", nullable = false)
    private Perfil solicitante;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_empleado_atiende")
    private PerfilEmpleado empleadoAtiende;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 10)
    private EstadoSolicitud estado;

    @Column(name = "fecha_solicitud", nullable = false)
    private LocalDateTime fechaSolicitud;

    @Column(name = "fecha_atencion")
    private LocalDateTime fechaAtencion;

    @Column(name = "fecha_envio")
    private LocalDateTime fechaEnvio;

    @Column(name = "motivo_rechazo", length = MAX_MOTIVO)
    private String motivoRechazo;

    @Column(name = "xml_generado", columnDefinition = "TEXT")
    private String xmlGenerado;

    /** Para JPA. */
    protected SolicitudDominio() {
    }

    protected SolicitudDominio(Perfil solicitante) {
        this.solicitante = Objects.requireNonNull(solicitante);
        this.estado = EstadoSolicitud.PENDIENTE;
        this.fechaSolicitud = LocalDateTime.now();
    }

    public abstract TipoTramite tipo();

    /** Dominio que se envía al registrador (la opción seleccionada o el dominio a transferir). */
    public abstract String dominioATramitar();

    /** Revisa que la solicitud esté lista para enviarse; si no, lanza ErrorNegocio. */
    protected abstract void exigirEnviable();

    /**
     * DOM-05 y DOM-07: la solicitud queda ENVIADA, a cargo del empleado, y
     * guarda el XML que se manda al registrador.
     */
    public final void enviar(PerfilEmpleado empleado, GeneradorXmlSolicitud generador) {
        exigirPendiente();
        exigirEnviable();
        LocalDateTime ahora = LocalDateTime.now().withNano(0);
        this.empleadoAtiende = Objects.requireNonNull(empleado);
        this.fechaAtencion = ahora;
        this.fechaEnvio = ahora;
        this.estado = EstadoSolicitud.ENVIADA;
        this.xmlGenerado = generador.generar(this);
    }

    /** DOM-05: la solicitud no es elegible y queda RECHAZADA con el motivo. */
    public void rechazar(PerfilEmpleado empleado, String motivo) {
        exigirPendiente();
        String texto = motivo == null ? "" : motivo.trim();
        if (texto.isEmpty() || texto.length() > MAX_MOTIVO) {
            throw new ErrorNegocio("FORMATO_INVALIDO", "Escribe el motivo del rechazo.",
                    Map.of("campos", Map.of("Motivo del rechazo",
                            texto.isEmpty() ? "Obligatorio" : "Máximo " + MAX_MOTIVO + " caracteres")));
        }
        this.empleadoAtiende = Objects.requireNonNull(empleado);
        this.fechaAtencion = LocalDateTime.now().withNano(0);
        this.motivoRechazo = texto;
        this.estado = EstadoSolicitud.RECHAZADA;
    }

    public boolean esPendiente() {
        return estado == EstadoSolicitud.PENDIENTE;
    }

    protected void exigirPendiente() {
        if (!esPendiente()) {
            throw new ErrorNegocio("SOLICITUD_ATENDIDA", "La solicitud " + numero() + " ya fue atendida.");
        }
    }

    /** "SD-0012": número que ven el cliente y el empleado. */
    public String numero() {
        return idSolicitud == null ? "SD-" : String.format("SD-%04d", idSolicitud);
    }

    /**
     * DOM-01 y DOM-02, "validar formato": letras, números y guiones, con una
     * extensión como .com o .co. Usa la misma regla de los sitios web.
     */
    public static boolean esNombreDominioValido(String nombre) {
        return SitioWeb.esDominioValido(nombre);
    }

    public static String normalizar(String nombre) {
        return SitioWeb.normalizarDominio(nombre);
    }

    public Long getIdSolicitud() {
        return idSolicitud;
    }

    public Perfil getSolicitante() {
        return solicitante;
    }

    public PerfilEmpleado getEmpleadoAtiende() {
        return empleadoAtiende;
    }

    public EstadoSolicitud getEstado() {
        return estado;
    }

    public LocalDateTime getFechaSolicitud() {
        return fechaSolicitud;
    }

    public LocalDateTime getFechaAtencion() {
        return fechaAtencion;
    }

    public LocalDateTime getFechaEnvio() {
        return fechaEnvio;
    }

    public String getMotivoRechazo() {
        return motivoRechazo;
    }

    public String getXmlGenerado() {
        return xmlGenerado;
    }
}
