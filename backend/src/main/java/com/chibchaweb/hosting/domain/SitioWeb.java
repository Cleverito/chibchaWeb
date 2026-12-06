package com.chibchaweb.hosting.domain;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

import com.chibchaweb.comun.excepcion.ErrorNegocio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Sitio web alojado para un cliente. Guarda el id del perfil del cliente
 * (y no el objeto) para que el módulo de Hosting no dependa de Perfiles.
 */
@Entity
@Table(name = "sitio_web")
public class SitioWeb {

    /** nombre.com, mi-tienda.com.co, ... */
    private static final Pattern DOMINIO =
            Pattern.compile("^(?=.{4,253}$)([a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?\\.)+[a-z]{2,24}$");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_sitio")
    private Long idSitio;

    @Column(name = "id_perfil_cliente", nullable = false)
    private Long idPerfilCliente;

    @Column(name = "nombre_dominio", nullable = false, length = 253, unique = true)
    private String nombreDominio;

    @Enumerated(EnumType.STRING)
    @Column(name = "plataforma", nullable = false, length = 10)
    private Plataforma plataforma;

    @Column(name = "estado", nullable = false, length = 10)
    private String estado;

    /** Para JPA. */
    protected SitioWeb() {
    }

    public SitioWeb(Long idPerfilCliente, String nombreDominio, Plataforma plataforma) {
        this.idPerfilCliente = Objects.requireNonNull(idPerfilCliente);
        this.estado = "ACTIVO";
        cambiarDatos(nombreDominio, plataforma);
    }

    public void cambiarDatos(String nombreDominio, Plataforma plataforma) {
        String dominio = normalizarDominio(nombreDominio);
        if (!esDominioValido(dominio)) {
            throw new ErrorNegocio("FORMATO_INVALIDO", "El nombre de dominio no es válido.",
                    java.util.Map.of("campos", java.util.Map.of("Nombre de dominio", "Formato nombre.com")));
        }
        this.nombreDominio = dominio;
        this.plataforma = Objects.requireNonNull(plataforma);
    }

    public static String normalizarDominio(String dominio) {
        return dominio == null ? "" : dominio.trim().toLowerCase(Locale.ROOT)
                .replaceFirst("^https?://", "").replaceFirst("^www\\.", "").replaceAll("/+$", "");
    }

    public static boolean esDominioValido(String dominio) {
        return dominio != null && DOMINIO.matcher(dominio).matches();
    }

    public Long getIdSitio() {
        return idSitio;
    }

    public Long getIdPerfilCliente() {
        return idPerfilCliente;
    }

    public String getNombreDominio() {
        return nombreDominio;
    }

    public Plataforma getPlataforma() {
        return plataforma;
    }

    public String getEstado() {
        return estado;
    }
}
