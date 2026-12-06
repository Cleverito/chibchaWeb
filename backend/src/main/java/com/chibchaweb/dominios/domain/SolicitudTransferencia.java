package com.chibchaweb.dominios.domain;

import java.util.LinkedHashMap;
import java.util.Map;

import com.chibchaweb.comun.excepcion.ErrorNegocio;
import com.chibchaweb.perfiles.domain.Perfil;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * DOM-02: transferencia a ChibchaWeb de un dominio que el cliente tiene con
 * otro proveedor. No pasa por la verificación de opciones: el empleado
 * revisa que sea transferible y la envía o la rechaza.
 */
@Entity
@DiscriminatorValue("TRANSFERENCIA")
public class SolicitudTransferencia extends SolicitudDominio {

    static final int MIN_CODIGO = 6;
    static final int MAX_CODIGO = 64;

    @Column(name = "nombre_dominio", length = 253)
    private String nombreDominio;

    @Column(name = "codigo_autorizacion", length = 100)
    private String codigoAutorizacion;

    /** Para JPA. */
    protected SolicitudTransferencia() {
    }

    public SolicitudTransferencia(Perfil solicitante, String nombreDominio, String codigoAutorizacion) {
        super(solicitante);
        String nombre = normalizar(nombreDominio);
        String codigo = codigoAutorizacion == null ? "" : codigoAutorizacion.trim();
        Map<String, String> campos = new LinkedHashMap<>();
        if (nombre.isEmpty()) {
            campos.put("Nombre del dominio", "Obligatorio");
        } else if (!esNombreDominioValido(nombre)) {
            campos.put("Nombre del dominio", "Formato nombre.com");
        }
        if (codigo.isEmpty()) {
            campos.put("Código de autorización", "Obligatorio");
        } else if (codigo.length() < MIN_CODIGO || codigo.length() > MAX_CODIGO || codigo.contains(" ")) {
            campos.put("Código de autorización", "Entre " + MIN_CODIGO + " y " + MAX_CODIGO + " caracteres, sin espacios");
        }
        if (!campos.isEmpty()) {
            throw new ErrorNegocio("FORMATO_INVALIDO", "Revisa los campos marcados antes de enviar la solicitud.",
                    Map.of("campos", campos));
        }
        this.nombreDominio = nombre;
        this.codigoAutorizacion = codigo;
    }

    @Override
    public TipoTramite tipo() {
        return TipoTramite.TRANSFERENCIA;
    }

    @Override
    public String dominioATramitar() {
        return nombreDominio;
    }

    /** El empleado ya confirmó que el dominio es transferible al aceptar. */
    @Override
    protected void exigirEnviable() {
    }

    /** "9Kx•••••••": lo que ve el cliente de su propio código. */
    public String codigoEnmascarado() {
        return codigoAutorizacion.substring(0, 3) + "•".repeat(codigoAutorizacion.length() - 3);
    }

    public String getNombreDominio() {
        return nombreDominio;
    }

    public String getCodigoAutorizacion() {
        return codigoAutorizacion;
    }
}
