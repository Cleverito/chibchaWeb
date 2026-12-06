package com.chibchaweb.perfiles.domain;

import com.chibchaweb.seguridad.domain.Usuario;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

/** Perfil de un empleado, gestor de perfiles, soporte técnico o administrador. */
@Entity
@Table(name = "perfil_empleado")
@DiscriminatorValue("EMPLEADO")
@PrimaryKeyJoinColumn(name = "id_perfil")
public class PerfilEmpleado extends Perfil {

    @Column(name = "cargo", length = 80)
    private String cargo;

    @Enumerated(EnumType.STRING)
    @Column(name = "nivel_soporte", length = 10)
    private NivelSoporte nivelSoporte;

    /** Para JPA. */
    protected PerfilEmpleado() {
    }

    public PerfilEmpleado(Usuario usuario) {
        super(usuario);
    }

    @Override
    public TipoPerfil tipo() {
        return TipoPerfil.EMPLEADO;
    }

    /** "Nivel 2" para soporte técnico; lo muestra la barra superior junto al rol. */
    public String descripcionNivel() {
        return nivelSoporte == null ? null : nivelSoporte.getNombre();
    }

    public String getCargo() {
        return cargo;
    }

    public NivelSoporte getNivelSoporte() {
        return nivelSoporte;
    }
}
