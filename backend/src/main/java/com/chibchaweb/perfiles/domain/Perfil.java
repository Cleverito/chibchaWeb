package com.chibchaweb.perfiles.domain;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import com.chibchaweb.comun.excepcion.ErrorNegocio;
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
 * <p>Template Method: completar y modificar siguen siempre los mismos pasos
 * (revisar el estado, validar, guardar los datos); cada tipo de perfil solo
 * redefine validarDatos con lo que le es propio.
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

    /**
     * Método plantilla de GDP-01, GDP-05, GDP-09 y GDC-01. Las subclases ya
     * asignaron sus campos propios (cargo, razón social...) antes de llamarlo.
     */
    public final void completar(DatosPerfil datos) {
        exigirPendiente();
        validar(datos);
        this.datosPerfil = datos;
        this.estado = EstadoPerfil.ACTIVO;
    }

    /** Método plantilla de las modificaciones. El tipo y número de documento no se pueden cambiar. */
    public final void modificar(DatosPerfil datos) {
        exigirModificable();
        DatosPerfil conMismoDocumento = datos.conDocumento(datosPerfil.getTipoDocumento(),
                datosPerfil.getNumeroDocumento());
        validar(conMismoDocumento);
        this.datosPerfil = conMismoDocumento;
    }

    /** Las subclases lo llaman antes de asignar sus campos propios. */
    protected final void exigirPendiente() {
        if (!estaPendiente()) {
            throw new ErrorNegocio("PERFIL_YA_COMPLETO", "El perfil ya fue completado; usa la opción Modificar.");
        }
    }

    protected final void exigirModificable() {
        if (estado == EstadoPerfil.INACTIVO) {
            throw new ErrorNegocio("PERFIL_INACTIVO", "El perfil está inhabilitado y no se puede modificar.");
        }
        if (estaPendiente()) {
            throw new ErrorNegocio("PERFIL_PENDIENTE", "El perfil aún no se ha completado; usa Completar perfil.");
        }
    }

    private void validar(DatosPerfil datos) {
        Map<String, String> campos = new LinkedHashMap<>();
        datos.validarFormato(campos);
        validarDatos(datos, campos);
        if (!campos.isEmpty()) {
            throw new ErrorNegocio("FORMATO_INVALIDO", "Revisa los campos marcados antes de enviar el formulario.",
                    Map.of("campos", campos));
        }
    }

    /** Paso variable de la plantilla: validaciones propias de cada tipo de perfil. */
    protected abstract void validarDatos(DatosPerfil datos, Map<String, String> campos);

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

}
