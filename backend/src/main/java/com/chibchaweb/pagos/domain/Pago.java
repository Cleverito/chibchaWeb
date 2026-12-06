package com.chibchaweb.pagos.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

import com.chibchaweb.comun.excepcion.ErrorNegocio;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;

/**
 * Pago hecho con una tarjeta de crédito. Template Method: registrarResultado
 * aplica siempre los mismos pasos con la respuesta de la entidad financiera
 * (aprobar o rechazar) y cada tipo de pago solo define aplicarEfectos.
 */
@Entity
@Table(name = "pago")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_pago", discriminatorType = DiscriminatorType.STRING, length = 10)
public abstract class Pago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pago")
    private Long idPago;

    @Column(name = "id_medio_pago", nullable = false)
    private Long idMedioPago;

    @Column(name = "monto", nullable = false, precision = 14, scale = 2)
    private BigDecimal monto;

    @Column(name = "moneda", nullable = false, length = 3)
    private String moneda;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 10)
    private EstadoPago estado;

    @Column(name = "codigo_autorizacion", length = 40)
    private String codigoAutorizacion;

    @Column(name = "motivo_rechazo", length = 200)
    private String motivoRechazo;

    @Enumerated(EnumType.STRING)
    @Column(name = "franquicia", nullable = false, length = 12)
    private Franquicia franquicia;

    @Column(name = "ultimos_digitos", nullable = false, length = 4)
    private String ultimosDigitos;

    /** Para JPA. */
    protected Pago() {
    }

    protected Pago(TarjetaCredito tarjeta, BigDecimal monto) {
        if (monto == null || monto.signum() <= 0) {
            throw new ErrorNegocio("SIN_MONTO", "No hay un monto pendiente por pagar.");
        }
        this.idMedioPago = Objects.requireNonNull(tarjeta.getIdMedioPago());
        this.franquicia = tarjeta.getFranquicia();
        this.ultimosDigitos = tarjeta.getUltimosDigitos();
        this.monto = monto;
        this.moneda = "COP";
        this.fecha = LocalDateTime.now();
        this.estado = EstadoPago.PENDIENTE;
    }

    /** Método plantilla: registra la respuesta de la entidad financiera. */
    public final void registrarResultado(ResultadoAutorizacion resultado) {
        if (estado != EstadoPago.PENDIENTE) {
            throw new ErrorNegocio("PAGO_YA_PROCESADO", "Este pago ya fue procesado.");
        }
        if (resultado.aprobada()) {
            this.estado = EstadoPago.APROBADO;
            this.codigoAutorizacion = resultado.codigo();
            aplicarEfectos();
        } else {
            this.estado = EstadoPago.FALLIDO;
            this.motivoRechazo = resultado.motivo();
        }
    }

    /** Paso variable: qué cambia en el perfil cuando el pago se aprueba. */
    protected abstract void aplicarEfectos();

    /** "VISA •••• 4417" */
    public String tarjetaEnmascarada() {
        return franquicia.name() + " •••• " + ultimosDigitos;
    }

    public Long getIdPago() {
        return idPago;
    }

    public Long getIdMedioPago() {
        return idMedioPago;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public String getMoneda() {
        return moneda;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public EstadoPago getEstado() {
        return estado;
    }

    public String getCodigoAutorizacion() {
        return codigoAutorizacion;
    }

    public String getMotivoRechazo() {
        return motivoRechazo;
    }

    public Franquicia getFranquicia() {
        return franquicia;
    }

    public String getUltimosDigitos() {
        return ultimosDigitos;
    }
}
