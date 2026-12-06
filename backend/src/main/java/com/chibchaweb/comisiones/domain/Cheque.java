package com.chibchaweb.comisiones.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

import com.chibchaweb.comun.excepcion.ErrorNegocio;
import com.chibchaweb.perfiles.domain.PerfilEmpleado;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/** Cheque con el que se paga la comisión de un distribuidor (COM-01). */
@Entity
@Table(name = "cheque")
public class Cheque {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cheque")
    private Long idCheque;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_comision", nullable = false, unique = true)
    private Comision comision;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_empleado_emisor", nullable = false)
    private PerfilEmpleado empleadoEmisor;

    @Column(name = "folio", nullable = false, length = 20, unique = true)
    private String folio;

    @Column(name = "monto", nullable = false, precision = 14, scale = 2)
    private BigDecimal monto;

    @Column(name = "nombre_beneficiario", nullable = false, length = 150)
    private String nombreBeneficiario;

    @Column(name = "fecha_emision", nullable = false)
    private LocalDate fechaEmision;

    /** Para JPA. */
    protected Cheque() {
    }

    /**
     * Static Factory Method: emite el cheque por el valor de la comisión, a
     * nombre del distribuidor, y deja la comisión PAGADA.
     */
    public static Cheque emitir(Comision comision, PerfilEmpleado empleado, GeneradorFolio generadorFolio) {
        Objects.requireNonNull(empleado);
        if (comision.getMontoComision().signum() <= 0) {
            throw new ErrorNegocio("SIN_MONTO", "La comisión de " + comision.getDistribuidor().getTitular() + " es $0.");
        }
        comision.marcarPagada();
        Cheque cheque = new Cheque();
        cheque.comision = comision;
        cheque.empleadoEmisor = empleado;
        cheque.monto = comision.getMontoComision();
        cheque.nombreBeneficiario = comision.getDistribuidor().getTitular();
        cheque.fechaEmision = LocalDate.now();
        cheque.folio = generadorFolio.siguienteFolio(cheque.fechaEmision);
        return cheque;
    }

    public Long getIdCheque() {
        return idCheque;
    }

    public Comision getComision() {
        return comision;
    }

    public PerfilEmpleado getEmpleadoEmisor() {
        return empleadoEmisor;
    }

    public String getFolio() {
        return folio;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public String getNombreBeneficiario() {
        return nombreBeneficiario;
    }

    public LocalDate getFechaEmision() {
        return fechaEmision;
    }
}
