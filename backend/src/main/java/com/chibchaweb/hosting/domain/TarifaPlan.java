package com.chibchaweb.hosting.domain;

import java.math.BigDecimal;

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

/** Precio de un plan de hosting para una periodicidad de pago. */
@Entity
@Table(name = "tarifa_plan")
public class TarifaPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tarifa")
    private Long idTarifa;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_plan", nullable = false)
    private PlanHosting plan;

    @Enumerated(EnumType.STRING)
    @Column(name = "periodicidad", nullable = false, length = 12)
    private Periodicidad periodicidad;

    @Column(name = "precio", nullable = false, precision = 14, scale = 2)
    private BigDecimal precio;

    @Column(name = "moneda", nullable = false, length = 3)
    private String moneda;

    /** Para JPA. */
    protected TarifaPlan() {
    }

    public Long getIdTarifa() {
        return idTarifa;
    }

    public Periodicidad getPeriodicidad() {
        return periodicidad;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public String getMoneda() {
        return moneda;
    }
}
