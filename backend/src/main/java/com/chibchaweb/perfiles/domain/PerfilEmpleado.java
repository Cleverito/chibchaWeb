package com.chibchaweb.perfiles.domain;

import java.time.LocalDate;
import java.util.Map;

import com.chibchaweb.seguridad.domain.RolUsuario;
import com.chibchaweb.seguridad.domain.Usuario;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

/** Perfil de un empleado, gestor de perfiles o soporte técnico. */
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

    @Column(name = "fecha_ingreso")
    private LocalDate fechaIngreso;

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

    /** GDP-01. nivelSoporte es null cuando no aplica. */
    public void completar(DatosPerfil datos, String cargo, NivelSoporte nivelSoporte, LocalDate fechaIngreso) {
        exigirPendiente();
        this.cargo = Direccion.limpiar(cargo);
        this.nivelSoporte = nivelSoporte;
        this.fechaIngreso = fechaIngreso;
        completar(datos);
    }

    /** GDP-02. La fecha de ingreso no se modifica. */
    public void modificar(DatosPerfil datos, String cargo, NivelSoporte nivelSoporte) {
        exigirModificable();
        this.cargo = Direccion.limpiar(cargo);
        this.nivelSoporte = nivelSoporte;
        modificar(datos);
    }

    @Override
    protected void validarDatos(DatosPerfil datos, Map<String, String> campos) {
        datos.validarNombres(campos);
        if (datos.getTipoDocumento() == TipoDocumento.NIT) {
            campos.put("Tipo de documento", "No aplica para personas");
        }
        if (cargo == null) {
            campos.put("Cargo", "Obligatorio");
        }
        if (fechaIngreso == null) {
            campos.put("Fecha de ingreso", "Obligatorio");
        } else if (fechaIngreso.isAfter(LocalDate.now().plusMonths(3))) {
            campos.put("Fecha de ingreso", "Máximo 3 meses después de hoy");
        }
        if (nivelSoporte == null && getUsuario().getRol() == RolUsuario.SOPORTE_TECNICO) {
            campos.put("Nivel de soporte", "Obligatorio para soporte técnico");
        }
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

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }
}
