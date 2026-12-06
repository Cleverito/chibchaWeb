package com.chibchaweb.perfiles.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;

/** Value object: datos personales comunes a todos los perfiles. */
@Embeddable
public class DatosPerfil {

    @Column(name = "nombres", length = 100)
    private String nombres;

    @Column(name = "apellidos", length = 100)
    private String apellidos;

    @Column(name = "tipo_documento", length = 30)
    private String tipoDocumento;

    @Column(name = "numero_documento", length = 30)
    private String numeroDocumento;

    @Column(name = "telefono", length = 30)
    private String telefono;

    @Column(name = "correo_contacto", length = 150)
    private String correoContacto;

    @Embedded
    private Direccion direccion;

    /** Para JPA. */
    protected DatosPerfil() {
    }

    public DatosPerfil(String nombres, String apellidos, String tipoDocumento, String numeroDocumento,
                       String telefono, String correoContacto, Direccion direccion) {
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.tipoDocumento = tipoDocumento;
        this.numeroDocumento = numeroDocumento;
        this.telefono = telefono;
        this.correoContacto = correoContacto;
        this.direccion = direccion;
    }

    /** Nombre completo: nombres y apellidos. */
    public String nombreCompleto() {
        String completo = ((nombres == null ? "" : nombres) + " " + (apellidos == null ? "" : apellidos)).trim();
        return completo.isEmpty() ? null : completo;
    }

    public String getNombres() {
        return nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public String getTipoDocumento() {
        return tipoDocumento;
    }

    public String getNumeroDocumento() {
        return numeroDocumento;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getCorreoContacto() {
        return correoContacto;
    }

    public Direccion getDireccion() {
        return direccion;
    }
}
