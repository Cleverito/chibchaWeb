package com.chibchaweb.pagos.domain;

import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;

/**
 * Medio de pago de un perfil (cliente o distribuidor, decisión 16). Guarda el
 * id del perfil para que el módulo de Pagos no dependa de Perfiles.
 */
@Entity
@Table(name = "medio_pago")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_medio", discriminatorType = DiscriminatorType.STRING, length = 20)
public abstract class MedioPago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_medio_pago")
    private Long idMedioPago;

    @Column(name = "id_perfil", nullable = false)
    private Long idPerfil;

    @Column(name = "titular", nullable = false, length = 150)
    private String titular;

    @Column(name = "activo", nullable = false)
    private boolean activo;

    /** Para JPA. */
    protected MedioPago() {
    }

    protected MedioPago(Long idPerfil, String titular) {
        this.idPerfil = Objects.requireNonNull(idPerfil);
        this.titular = Objects.requireNonNull(titular).trim();
        this.activo = true;
    }

    /** Texto para mostrar sin datos sensibles, por ejemplo "•••• 4417". */
    public abstract String enmascarar();

    public void desactivar() {
        this.activo = false;
    }

    public Long getIdMedioPago() {
        return idMedioPago;
    }

    public Long getIdPerfil() {
        return idPerfil;
    }

    public String getTitular() {
        return titular;
    }

    public boolean isActivo() {
        return activo;
    }
}
