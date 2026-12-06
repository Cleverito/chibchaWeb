package com.chibchaweb.perfiles.domain;

import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

/**
 * Value object: datos personales comunes a todos los perfiles. El constructor
 * normaliza lo que se ingresó (espacios, formato del teléfono y del NIT) y
 * validarFormato dice qué campos tienen un formato incorrecto, con el texto
 * que muestra la ventana "Hay datos con formato incorrecto".
 */
@Embeddable
public class DatosPerfil {

    private static final String CORREO = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$";
    private static final String LETRAS = "^[\\p{L}][\\p{L} .'-]*$";

    @Column(name = "nombres", length = 100)
    private String nombres;

    @Column(name = "apellidos", length = 100)
    private String apellidos;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_documento", length = 30)
    private TipoDocumento tipoDocumento;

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

    public DatosPerfil(String nombres, String apellidos, TipoDocumento tipoDocumento, String numeroDocumento,
                       String telefono, String correoContacto, Direccion direccion) {
        this.nombres = Direccion.limpiar(nombres);
        this.apellidos = Direccion.limpiar(apellidos);
        this.tipoDocumento = tipoDocumento;
        this.numeroDocumento = normalizarDocumento(tipoDocumento, numeroDocumento);
        this.telefono = normalizarTelefono(telefono);
        this.correoContacto = correoContacto == null || correoContacto.isBlank()
                ? null : correoContacto.trim().toLowerCase(Locale.ROOT);
        this.direccion = direccion == null ? new Direccion(null, null, null, null, null) : direccion;
    }

    /** Los mismos datos con otro documento (al modificar, el documento no cambia). */
    public DatosPerfil conDocumento(TipoDocumento tipo, String numero) {
        DatosPerfil copia = new DatosPerfil(nombres, apellidos, tipo, numero, telefono, correoContacto, direccion);
        copia.numeroDocumento = numero;
        return copia;
    }

    /** Documento, teléfono, correo y dirección: lo que exigen todos los perfiles. */
    public void validarFormato(Map<String, String> campos) {
        if (tipoDocumento == null) {
            campos.put("Tipo de documento", "Obligatorio");
        }
        validarDocumento(campos);
        if (!Direccion.lleno(correoContacto)) {
            campos.put("Correo de contacto", "Obligatorio");
        } else if (!correoContacto.matches(CORREO)) {
            campos.put("Correo de contacto", "Formato nombre@correo.com");
        }
        if (!Direccion.lleno(telefono)) {
            campos.put("Teléfono", "Obligatorio");
        } else if (!telefono.matches("\\+57 \\d{3} \\d{3} \\d{4}")) {
            campos.put("Teléfono", "10 dígitos");
        }
        if (!direccion.esValida()) {
            campos.put("Dirección", "Obligatorio");
        }
    }

    /** Nombres y apellidos de una persona (cliente y empleado; el distribuidor usa la razón social). */
    public void validarNombres(Map<String, String> campos) {
        validarTexto(campos, "Nombres", nombres);
        validarTexto(campos, "Apellidos", apellidos);
    }

    private static void validarTexto(Map<String, String> campos, String campo, String valor) {
        if (!Direccion.lleno(valor)) {
            campos.put(campo, "Obligatorio");
        } else if (!valor.matches(LETRAS)) {
            campos.put(campo, "Solo letras");
        }
    }

    private void validarDocumento(Map<String, String> campos) {
        String campo = tipoDocumento == TipoDocumento.NIT ? "NIT" : "Número de documento";
        if (!Direccion.lleno(numeroDocumento)) {
            campos.put(campo, "Obligatorio");
            return;
        }
        if (tipoDocumento == null) {
            return;
        }
        switch (tipoDocumento) {
            case CC, CE -> {
                if (!numeroDocumento.matches("\\d+")) {
                    campos.put(campo, "Solo números");
                } else if (numeroDocumento.length() < 6 || numeroDocumento.length() > 10) {
                    campos.put(campo, "Entre 6 y 10 dígitos");
                }
            }
            case PASAPORTE -> {
                if (!numeroDocumento.matches("[A-Z0-9]{6,12}")) {
                    campos.put(campo, "6 a 12 letras o números");
                }
            }
            case NIT -> {
                if (!numeroDocumento.matches("\\d{3}\\.\\d{3}\\.\\d{3}-\\d")) {
                    campos.put(campo, "Formato 900.123.456-7");
                }
            }
        }
    }

    /** CC y CE sin puntos ni espacios; NIT con el formato 900.123.456-7. */
    static String normalizarDocumento(TipoDocumento tipo, String numero) {
        if (numero == null || numero.isBlank()) {
            return null;
        }
        String limpio = numero.trim().toUpperCase(Locale.ROOT);
        if (tipo == TipoDocumento.NIT) {
            String digitos = limpio.replaceAll("[^0-9]", "");
            return digitos.length() == 10
                    ? digitos.substring(0, 3) + "." + digitos.substring(3, 6) + "." + digitos.substring(6, 9)
                      + "-" + digitos.charAt(9)
                    : limpio;
        }
        return tipo == TipoDocumento.PASAPORTE ? limpio.replaceAll("\\s", "") : limpio.replaceAll("[\\s.]", "");
    }

    /** "3204187766", "+57 320 418 7766" o "320-418-7766" → "+57 320 418 7766". */
    static String normalizarTelefono(String telefono) {
        if (telefono == null || telefono.isBlank()) {
            return null;
        }
        String digitos = telefono.replaceAll("[\\s()-]", "");
        if (digitos.startsWith("+57")) {
            digitos = digitos.substring(3);
        } else if (digitos.startsWith("57") && digitos.length() == 12) {
            digitos = digitos.substring(2);
        }
        if (digitos.matches("\\d{10}")) {
            return "+57 " + digitos.substring(0, 3) + " " + digitos.substring(3, 6) + " " + digitos.substring(6);
        }
        return telefono.trim();
    }

    /** Nombre completo: nombres y apellidos. */
    public String nombreCompleto() {
        String completo = ((nombres == null ? "" : nombres) + " " + (apellidos == null ? "" : apellidos)).trim();
        return completo.isEmpty() ? null : completo;
    }

    public boolean mismoDocumento(DatosPerfil otro) {
        return otro != null && tipoDocumento == otro.tipoDocumento
                && Objects.equals(numeroDocumento, otro.numeroDocumento);
    }

    public String getNombres() {
        return nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public TipoDocumento getTipoDocumento() {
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
