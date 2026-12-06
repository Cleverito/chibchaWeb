package com.chibchaweb.pagos.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Costo por dominio tramitado que pagan los distribuidores, vigente desde una fecha. */
@Entity
@Table(name = "tarifa_dominio")
public class TarifaDominio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tarifa_dominio")
    private Long idTarifaDominio;

    @Column(name = "costo_unitario", nullable = false, precision = 14, scale = 2)
    private BigDecimal costoUnitario;

    @Column(name = "moneda", nullable = false, length = 3)
    private String moneda;

    @Column(name = "vigente_desde", nullable = false)
    private LocalDate vigenteDesde;

    /** Para JPA. */
    protected TarifaDominio() {
    }

    public BigDecimal getCostoUnitario() {
        return costoUnitario;
    }

    public String getMoneda() {
        return moneda;
    }

    public LocalDate getVigenteDesde() {
        return vigenteDesde;
    }
}
