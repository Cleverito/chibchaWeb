package com.chibchaweb.dominios.domain;

import java.time.LocalDate;
import java.util.Objects;

import com.chibchaweb.comun.excepcion.ErrorNegocio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/**
 * Dominio que ChibchaWeb ya envió al registrador: el "acumulado del cliente"
 * de la postcondición de DOM-05. Se llega al cliente por la solicitud.
 */
@Entity
@Table(name = "dominio_tramitado")
public class DominioTramitado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_dominio")
    private Long idDominio;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_solicitud", nullable = false, unique = true)
    private SolicitudDominio solicitud;

    @Column(name = "nombre_dominio", nullable = false, length = 253)
    private String nombreDominio;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_tramite", nullable = false, length = 15)
    private TipoTramite tipoTramite;

    @Column(name = "fecha_tramite", nullable = false)
    private LocalDate fechaTramite;

    /** Para JPA. */
    protected DominioTramitado() {
    }

    private DominioTramitado(SolicitudDominio solicitud) {
        this.solicitud = solicitud;
        this.nombreDominio = solicitud.dominioATramitar();
        this.tipoTramite = solicitud.tipo();
        this.fechaTramite = solicitud.getFechaEnvio().toLocalDate();
    }

    /** Se crea solo a partir de una solicitud ya enviada al registrador. */
    public static DominioTramitado de(SolicitudDominio solicitud) {
        Objects.requireNonNull(solicitud);
        if (solicitud.getEstado() != EstadoSolicitud.ENVIADA) {
            throw new ErrorNegocio("La solicitud aún no se ha enviado al registrador.");
        }
        return new DominioTramitado(solicitud);
    }

    public Long getIdDominio() {
        return idDominio;
    }

    public SolicitudDominio getSolicitud() {
        return solicitud;
    }

    public String getNombreDominio() {
        return nombreDominio;
    }

    public TipoTramite getTipoTramite() {
        return tipoTramite;
    }

    public LocalDate getFechaTramite() {
        return fechaTramite;
    }
}
