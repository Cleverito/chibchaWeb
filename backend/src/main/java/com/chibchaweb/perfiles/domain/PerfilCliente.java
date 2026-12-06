package com.chibchaweb.perfiles.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

import com.chibchaweb.hosting.domain.Periodicidad;
import com.chibchaweb.hosting.domain.PlanHosting;
import com.chibchaweb.seguridad.domain.Usuario;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

/** Perfil de un cliente, con el plan de hosting que tiene contratado. */
@Entity
@Table(name = "perfil_cliente")
@DiscriminatorValue("CLIENTE")
@PrimaryKeyJoinColumn(name = "id_perfil")
public class PerfilCliente extends Perfil {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_plan")
    private PlanHosting plan;

    @Enumerated(EnumType.STRING)
    @Column(name = "periodicidad", length = 12)
    private Periodicidad periodicidad;

    @Column(name = "fecha_proximo_vencimiento")
    private LocalDateTime fechaProximoVencimiento;

    /** Para JPA. */
    protected PerfilCliente() {
    }

    public PerfilCliente(Usuario usuario) {
        super(usuario);
    }

    @Override
    public TipoPerfil tipo() {
        return TipoPerfil.CLIENTE;
    }

    /**
     * Asigna el plan y la periodicidad de pago. Al contratar por primera vez
     * el primer pago vence ese mismo día; un cambio de plan conserva la fecha.
     */
    public void contratarPlan(PlanHosting plan, Periodicidad periodicidad) {
        this.plan = Objects.requireNonNull(plan);
        this.periodicidad = Objects.requireNonNull(periodicidad);
        if (fechaProximoVencimiento == null) {
            this.fechaProximoVencimiento = LocalDate.now().atStartOfDay();
        }
    }

    public boolean tienePlan() {
        return plan != null;
    }

    /** PAG-01: precio del plan según la periodicidad contratada. */
    public java.math.BigDecimal calcularMontoAPagar() {
        if (plan == null || periodicidad == null) {
            throw new com.chibchaweb.comun.excepcion.ErrorNegocio("SIN_PLAN",
                    "Aún no tienes un plan de hosting asignado. El gestor de perfiles lo asigna a tu cuenta.");
        }
        return plan.precio(periodicidad);
    }

    /** Fecha hasta la que queda cubierto el servicio al pagar el periodo actual. */
    public LocalDateTime finDelPeriodo() {
        return fechaProximoVencimiento.plusMonths(periodicidad.getMeses());
    }

    /** Efecto de un pago aprobado (PAG-02): el vencimiento avanza un periodo. */
    public void registrarPago() {
        this.fechaProximoVencimiento = finDelPeriodo();
    }

    @Override
    protected void validarDatos(DatosPerfil datos, Map<String, String> campos) {
        datos.validarNombres(campos);
        if (datos.getTipoDocumento() == TipoDocumento.NIT) {
            campos.put("Tipo de documento", "No aplica para personas");
        }
        if (datos.getDireccion().getPais() == null) {
            campos.put("País", "Obligatorio");
        }
        if (datos.getDireccion().getCiudad() == null) {
            campos.put("Ciudad", "Obligatorio");
        }
    }

    public PlanHosting getPlan() {
        return plan;
    }

    public Periodicidad getPeriodicidad() {
        return periodicidad;
    }

    public LocalDateTime getFechaProximoVencimiento() {
        return fechaProximoVencimiento;
    }
}
