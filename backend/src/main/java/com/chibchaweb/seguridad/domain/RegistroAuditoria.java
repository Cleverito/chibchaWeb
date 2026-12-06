package com.chibchaweb.seguridad.domain;

import java.time.LocalDateTime;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Registro de una operación importante del sistema (RNF-AUD-01). */
@Entity
@Table(name = "registro_auditoria")
public class RegistroAuditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_registro")
    private Long idRegistro;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @Column(name = "accion", nullable = false, length = 60)
    private String accion;

    @Column(name = "entidad_afectada", nullable = false, length = 60)
    private String entidadAfectada;

    @Column(name = "detalle", columnDefinition = "text")
    private String detalle;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    /** Para JPA. */
    protected RegistroAuditoria() {
    }

    private RegistroAuditoria(Usuario usuario, String accion, String entidadAfectada, String detalle) {
        this.usuario = Objects.requireNonNull(usuario);
        this.accion = Objects.requireNonNull(accion);
        this.entidadAfectada = Objects.requireNonNull(entidadAfectada);
        this.detalle = detalle;
        this.fechaHora = LocalDateTime.now();
    }

    /**
     * Static Factory Method: el registro nace completo y con la fecha y hora actuales.
     */
    public static RegistroAuditoria crear(Usuario usuario, String accion, String entidad, String detalle) {
        return new RegistroAuditoria(usuario, accion, entidad, detalle);
    }

    public Long getIdRegistro() {
        return idRegistro;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public String getAccion() {
        return accion;
    }

    public String getEntidadAfectada() {
        return entidadAfectada;
    }

    public String getDetalle() {
        return detalle;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }
}
