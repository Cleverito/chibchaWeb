package com.chibchaweb.perfiles.domain;

import com.chibchaweb.seguridad.domain.Usuario;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

/** Perfil de un distribuidor: lleva la cuenta de los dominios que maneja. */
@Entity
@Table(name = "perfil_distribuidor")
@DiscriminatorValue("DISTRIBUIDOR")
@PrimaryKeyJoinColumn(name = "id_perfil")
public class PerfilDistribuidor extends Perfil {

    @Column(name = "razon_social", length = 150)
    private String razonSocial;

    @Enumerated(EnumType.STRING)
    @Column(name = "categoria", nullable = false, length = 10)
    private CategoriaDistribuidor categoria;

    @Column(name = "total_dominios", nullable = false)
    private Integer totalDominios;

    @Column(name = "dominios_pendientes_facturar", nullable = false)
    private Integer dominiosPendientesFacturar;

    /** Para JPA. */
    protected PerfilDistribuidor() {
    }

    public PerfilDistribuidor(Usuario usuario) {
        super(usuario);
        this.categoria = CategoriaDistribuidor.BASICO;
        this.totalDominios = 0;
        this.dominiosPendientesFacturar = 0;
    }

    @Override
    public TipoPerfil tipo() {
        return TipoPerfil.DISTRIBUIDOR;
    }

    /** El titular de un distribuidor es su razón social. */
    @Override
    public String getTitular() {
        return razonSocial != null && !razonSocial.isBlank() ? razonSocial : super.getTitular();
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public CategoriaDistribuidor getCategoria() {
        return categoria;
    }

    public Integer getTotalDominios() {
        return totalDominios;
    }

    public Integer getDominiosPendientesFacturar() {
        return dominiosPendientesFacturar;
    }
}
