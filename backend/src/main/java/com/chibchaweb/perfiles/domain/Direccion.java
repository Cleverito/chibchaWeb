package com.chibchaweb.perfiles.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Value object: dirección del titular del perfil. */
@Embeddable
public class Direccion {

    @Column(name = "pais", length = 60)
    private String pais;

    @Column(name = "departamento", length = 60)
    private String departamento;

    @Column(name = "ciudad", length = 60)
    private String ciudad;

    @Column(name = "codigo_postal", length = 15)
    private String codigoPostal;

    @Column(name = "linea_direccion", length = 200)
    private String lineaDireccion;

    /** Para JPA. */
    protected Direccion() {
    }

    public Direccion(String pais, String departamento, String ciudad, String codigoPostal, String lineaDireccion) {
        this.pais = pais;
        this.departamento = departamento;
        this.ciudad = ciudad;
        this.codigoPostal = codigoPostal;
        this.lineaDireccion = lineaDireccion;
    }

    /** Revisa que todos los campos estén diligenciados (validación del formulario de GDC-01). */
    public boolean esValida() {
        return lleno(pais) && lleno(departamento) && lleno(ciudad) && lleno(codigoPostal) && lleno(lineaDireccion);
    }

    private static boolean lleno(String valor) {
        return valor != null && !valor.isBlank();
    }

    public String getPais() {
        return pais;
    }

    public String getDepartamento() {
        return departamento;
    }

    public String getCiudad() {
        return ciudad;
    }

    public String getCodigoPostal() {
        return codigoPostal;
    }

    public String getLineaDireccion() {
        return lineaDireccion;
    }
}
