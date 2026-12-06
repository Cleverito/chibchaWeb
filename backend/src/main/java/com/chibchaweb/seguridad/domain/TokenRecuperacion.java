package com.chibchaweb.seguridad.domain;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Código de un solo uso para restablecer la contraseña (AUTH-03).
 * Solo se guarda el hash del código, nunca el código.
 */
@Entity
@Table(name = "token_recuperacion")
public class TokenRecuperacion {

    public static final int MINUTOS_VIGENCIA = 15;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_token")
    private Long idToken;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @Column(name = "token_hash", nullable = false)
    private String tokenHash;

    @Column(name = "fecha_expiracion", nullable = false)
    private LocalDateTime fechaExpiracion;

    @Column(name = "usado", nullable = false)
    private Boolean usado;

    /** Para JPA. */
    protected TokenRecuperacion() {
    }

    private TokenRecuperacion(Usuario usuario, String tokenHash, LocalDateTime fechaExpiracion) {
        this.usuario = usuario;
        this.tokenHash = tokenHash;
        this.fechaExpiracion = fechaExpiracion;
        this.usado = false;
    }

    /**
     * Static Factory Method: crea el token con el código ya codificado y su vencimiento.
     */
    public static TokenRecuperacion generar(Usuario usuario, String codigoPlano,
                                            CodificadorContrasena codificador, int vigenciaMinutos) {
        return new TokenRecuperacion(usuario, codificador.codificar(codigoPlano),
                LocalDateTime.now().plusMinutes(vigenciaMinutos));
    }

    /** "true" si no se ha usado y no ha vencido. */
    public boolean estaVigente() {
        return !usado && LocalDateTime.now().isBefore(fechaExpiracion);
    }

    /** Compara el código que ingresó el usuario con el hash guardado. */
    public boolean coincide(String codigoPlano, CodificadorContrasena codificador) {
        return codigoPlano != null && codificador.coincide(codigoPlano, tokenHash);
    }

    public void marcarUsado() {
        this.usado = true;
    }

    public Long getIdToken() {
        return idToken;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public LocalDateTime getFechaExpiracion() {
        return fechaExpiracion;
    }

    public Boolean getUsado() {
        return usado;
    }
}
