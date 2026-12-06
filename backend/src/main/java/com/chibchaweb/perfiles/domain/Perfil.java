package com.chibchaweb.perfiles.domain;

import java.time.LocalDateTime;
import java.util.Objects;

import com.chibchaweb.seguridad.domain.Usuario;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/**
 * Perfil de negocio de un usuario. Se crea vacío en GDU-01 (estado
 * PENDIENTE_COMPLETAR) y lo completa el cliente o el gestor de perfiles.
 *
 * <p>Paso 1: solo lo necesario para crear, consultar e inhabilitar el perfil.
 * Completar y modificar (Template Method con validarDatos) llegan en el paso 2.
 */
@Entity
@Table(name = "perfil")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "tipo_perfil", discriminatorType = DiscriminatorType.STRING, length = 15)
public abstract class Perfil {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_perfil")
    private Long idPerfil;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false, unique = true)
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoPerfil estado;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Embedded
    private DatosPerfil datosPerfil;

    /** Para JPA. */
    protected Perfil() {
    }

    /** Perfil vacío, pendiente de completar. */
    protected Perfil(Usuario usuario) {
        this.usuario = Objects.requireNonNull(usuario);
        this.estado = EstadoPerfil.PENDIENTE_COMPLETAR;
        this.fechaCreacion = LocalDateTime.now();
    }

    public abstract TipoPerfil tipo();

    /** Nombre del titular del perfil, o vacío si aún no se ha completado. */
    public String getTitular() {
        return datosPerfil == null ? null : datosPerfil.nombreCompleto();
    }

    public boolean estaActivo() {
        return estado == EstadoPerfil.ACTIVO;
    }

    public boolean estaPendiente() {
        return estado == EstadoPerfil.PENDIENTE_COMPLETAR;
    }

    /** Inhabilita el perfil (decisión 13). */
    public void desactivar() {
        this.estado = EstadoPerfil.INACTIVO;
    }

    /** Ver si el perfil pertenece a un usuario (lo usan los casos de uso del cliente). */
    public boolean perteneceA(Long idUsuario) {
        return usuario.getIdUsuario().equals(idUsuario);
    }

    public Long getIdPerfil() {
        return idPerfil;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public EstadoPerfil getEstado() {
        return estado;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public DatosPerfil getDatosPerfil() {
        return datosPerfil;
    }

    protected void setDatosPerfil(DatosPerfil datosPerfil) {
        this.datosPerfil = datosPerfil;
    }

    protected void setEstado(EstadoPerfil estado) {
        this.estado = estado;
    }
}
