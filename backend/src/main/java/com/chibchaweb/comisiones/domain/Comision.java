package com.chibchaweb.comisiones.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import com.chibchaweb.comun.excepcion.ErrorNegocio;
import com.chibchaweb.pagos.domain.Pago;
import com.chibchaweb.pagos.domain.PagoDominios;
import com.chibchaweb.perfiles.domain.PerfilDistribuidor;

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

/**
 * COM-02 Calcular comisión: el porcentaje de la categoría del distribuidor
 * (10 % básico, 15 % premium) sobre lo que pagó por dominios en el periodo.
 */
@Entity
@Table(name = "comision")
public class Comision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_comision")
    private Long idComision;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_perfil_distribuidor", nullable = false)
    private PerfilDistribuidor distribuidor;

    @Column(name = "periodo_inicio", nullable = false)
    private LocalDate periodoInicio;

    @Column(name = "periodo_fin", nullable = false)
    private LocalDate periodoFin;

    @Column(name = "monto_base", nullable = false, precision = 14, scale = 2)
    private BigDecimal montoBase;

    @Column(name = "porcentaje", nullable = false, precision = 5, scale = 2)
    private BigDecimal porcentaje;

    @Column(name = "monto_comision", nullable = false, precision = 14, scale = 2)
    private BigDecimal montoComision;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 10)
    private EstadoComision estado;

    /** Para JPA. */
    protected Comision() {
    }

    private Comision(PerfilDistribuidor distribuidor, LocalDate periodoInicio, LocalDate periodoFin,
                     BigDecimal montoBase) {
        this.distribuidor = distribuidor;
        this.periodoInicio = periodoInicio;
        this.periodoFin = periodoFin;
        this.montoBase = montoBase.setScale(2, RoundingMode.HALF_UP);
        this.porcentaje = BigDecimal.valueOf(distribuidor.porcentajeComision()).setScale(2);
        this.montoComision = this.montoBase.multiply(porcentaje)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        this.estado = EstadoComision.PENDIENTE;
    }

    /** Calcula la comisión del periodo con los pagos aprobados del distribuidor. */
    public static Comision calcular(PerfilDistribuidor distribuidor, LocalDate periodoInicio, LocalDate periodoFin,
                                    List<PagoDominios> pagosAprobados) {
        Objects.requireNonNull(distribuidor);
        if (periodoFin.isBefore(periodoInicio)) {
            throw new ErrorNegocio("El periodo termina antes de empezar.");
        }
        BigDecimal base = pagosAprobados.stream()
                .peek(p -> {
                    if (!p.getDistribuidor().getIdPerfil().equals(distribuidor.getIdPerfil())) {
                        throw new IllegalArgumentException("El pago es de otro distribuidor.");
                    }
                })
                .map(Pago::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new Comision(distribuidor, periodoInicio, periodoFin, base);
    }

    /** Se llama al emitir el cheque. */
    void marcarPagada() {
        if (estado == EstadoComision.PAGADA) {
            throw new ErrorNegocio("COMISION_PAGADA", "La comisión de " + distribuidor.getTitular() + " ya se pagó.");
        }
        this.estado = EstadoComision.PAGADA;
    }

    public Long getIdComision() {
        return idComision;
    }

    public PerfilDistribuidor getDistribuidor() {
        return distribuidor;
    }

    public LocalDate getPeriodoInicio() {
        return periodoInicio;
    }

    public LocalDate getPeriodoFin() {
        return periodoFin;
    }

    public BigDecimal getMontoBase() {
        return montoBase;
    }

    public BigDecimal getPorcentaje() {
        return porcentaje;
    }

    public BigDecimal getMontoComision() {
        return montoComision;
    }

    public EstadoComision getEstado() {
        return estado;
    }
}
