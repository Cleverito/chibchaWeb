package com.chibchaweb.perfiles.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * Value object: dirección del titular del perfil. Cada formulario pide
 * distintos campos (el de empleado solo la dirección; el de cliente también
 * país y ciudad), así que esValida solo exige la línea de dirección y cada
 * perfil revisa los demás.
 */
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
        this.pais = limpiar(pais);
        this.departamento = limpiar(departamento);
        this.ciudad = limpiar(ciudad);
        this.codigoPostal = limpiar(codigoPostal);
        this.lineaDireccion = limpiar(lineaDireccion);
    }

    public boolean esValida() {
        return lleno(lineaDireccion);
    }

    static boolean lleno(String valor) {
        return valor != null && !valor.isBlank();
    }

    static String limpiar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim().replaceAll("\\s+", " ");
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
