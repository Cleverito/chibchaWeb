package com.chibchaweb.dominios.domain;

import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Uno de los hasta tres nombres que propone el cliente en una solicitud de registro. */
@Entity
@Table(name = "opcion_dominio")
public class OpcionDominio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_opcion")
    private Long idOpcion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_solicitud", nullable = false)
    private SolicitudRegistro solicitud;

    @Column(name = "nombre_dominio", nullable = false, length = 253)
    private String nombreDominio;

    @Column(name = "prioridad", nullable = false)
    private Integer prioridad;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_verificacion", nullable = false, length = 15)
    private EstadoVerificacion estadoVerificacion;

    @Column(name = "seleccionada", nullable = false)
    private boolean seleccionada;

    /** Para JPA. */
    protected OpcionDominio() {
    }

    OpcionDominio(SolicitudRegistro solicitud, String nombreDominio, int prioridad) {
        this.solicitud = Objects.requireNonNull(solicitud);
        this.nombreDominio = nombreDominio;
        this.prioridad = prioridad;
        this.estadoVerificacion = EstadoVerificacion.PENDIENTE;
    }

    /** La opción está libre en el registrador: queda como la elegida. */
    void marcarDisponible() {
        this.estadoVerificacion = EstadoVerificacion.DISPONIBLE;
        this.seleccionada = true;
    }

    /** La opción ya está tomada: se descarta y se pasa a la siguiente. */
    void descartar() {
        this.estadoVerificacion = EstadoVerificacion.NO_DISPONIBLE;
    }

    public boolean estaPorVerificar() {
        return estadoVerificacion == EstadoVerificacion.PENDIENTE;
    }

    public Long getIdOpcion() {
        return idOpcion;
    }

    public String getNombreDominio() {
        return nombreDominio;
    }

    public Integer getPrioridad() {
        return prioridad;
    }

    public EstadoVerificacion getEstadoVerificacion() {
        return estadoVerificacion;
    }

    public boolean isSeleccionada() {
        return seleccionada;
    }
}
