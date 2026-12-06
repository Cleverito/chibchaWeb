package com.chibchaweb.pagos.domain;

import java.math.BigDecimal;
import java.util.Objects;

import com.chibchaweb.perfiles.domain.PerfilDistribuidor;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

/** Pago de los dominios tramitados por un distribuidor (PAG-04). */
@Entity
@DiscriminatorValue("DOMINIOS")
public class PagoDominios extends Pago {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_perfil_distribuidor")
    private PerfilDistribuidor distribuidor;

    /** Dominios que cubre este pago; si llegan más mientras se procesa, quedan para el siguiente. */
    @Column(name = "cantidad_dominios")
    private Integer cantidadDominios;

    /** Para JPA. */
    protected PagoDominios() {
    }

    public PagoDominios(PerfilDistribuidor distribuidor, TarjetaCredito tarjeta, BigDecimal costoUnitario) {
        super(tarjeta, distribuidor.calcularMontoAPagar(costoUnitario));
        this.distribuidor = Objects.requireNonNull(distribuidor);
        this.cantidadDominios = distribuidor.getDominiosPendientesFacturar();
    }

    /** Los dominios cobrados quedan marcados como facturados. */
    @Override
    protected void aplicarEfectos() {
        distribuidor.marcarDominiosFacturados(cantidadDominios);
    }

    public PerfilDistribuidor getDistribuidor() {
        return distribuidor;
    }

    public Integer getCantidadDominios() {
        return cantidadDominios;
    }
}
