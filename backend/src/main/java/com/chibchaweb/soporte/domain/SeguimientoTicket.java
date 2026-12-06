package com.chibchaweb.soporte.domain;

import java.time.LocalDateTime;
import java.util.Objects;

import com.chibchaweb.perfiles.domain.NivelSoporte;
import com.chibchaweb.perfiles.domain.PerfilEmpleado;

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

/** Una entrada del historial del ticket: quién la hizo, en qué nivel y con qué comentario. */
@Entity
@Table(name = "seguimiento_ticket")
public class SeguimientoTicket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_seguimiento")
    private Long idSeguimiento;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_ticket", nullable = false)
    private Ticket ticket;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_empleado", nullable = false)
    private PerfilEmpleado empleado;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_accion", nullable = false, length = 15)
    private TipoAccion tipoAccion;

    /** Nivel del ticket cuando se hizo la acción (en un escalamiento, el nivel de origen). */
    @Enumerated(EnumType.STRING)
    @Column(name = "nivel", nullable = false, length = 10)
    private NivelSoporte nivel;

    @Column(name = "comentario", columnDefinition = "TEXT")
    private String comentario;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    /** Para JPA. */
    protected SeguimientoTicket() {
    }

    SeguimientoTicket(Ticket ticket, PerfilEmpleado empleado, TipoAccion tipoAccion, NivelSoporte nivel,
                      String comentario) {
        this.ticket = Objects.requireNonNull(ticket);
        this.empleado = Objects.requireNonNull(empleado);
        this.tipoAccion = tipoAccion;
        this.nivel = nivel;
        this.comentario = comentario;
        this.fechaHora = LocalDateTime.now();
    }

    public Long getIdSeguimiento() {
        return idSeguimiento;
    }

    public Ticket getTicket() {
        return ticket;
    }

    public PerfilEmpleado getEmpleado() {
        return empleado;
    }

    public TipoAccion getTipoAccion() {
        return tipoAccion;
    }

    public NivelSoporte getNivel() {
        return nivel;
    }

    public String getComentario() {
        return comentario;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }
}
