package com.chibchaweb.perfiles.domain;

import java.time.LocalDateTime;

import com.chibchaweb.hosting.domain.Periodicidad;
import com.chibchaweb.seguridad.domain.Usuario;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

/** Perfil de un cliente. El plan de hosting se agrega en el paso 2. */
@Entity
@Table(name = "perfil_cliente")
@DiscriminatorValue("CLIENTE")
@PrimaryKeyJoinColumn(name = "id_perfil")
public class PerfilCliente extends Perfil {

    @Enumerated(EnumType.STRING)
    @Column(name = "periodicidad", length = 12)
    private Periodicidad periodicidad;

    @Column(name = "fecha_proximo_vencimiento")
    private LocalDateTime fechaProximoVencimiento;

    /** Para JPA. */
    protected PerfilCliente() {
    }

    public PerfilCliente(Usuario usuario) {
        super(usuario);
    }

    @Override
    public TipoPerfil tipo() {
        return TipoPerfil.CLIENTE;
    }

    public Periodicidad getPeriodicidad() {
        return periodicidad;
    }

    public LocalDateTime getFechaProximoVencimiento() {
        return fechaProximoVencimiento;
    }
}
