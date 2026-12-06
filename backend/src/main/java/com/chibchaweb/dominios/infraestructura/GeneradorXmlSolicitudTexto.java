package com.chibchaweb.dominios.infraestructura;

import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Component;

import com.chibchaweb.dominios.domain.GeneradorXmlSolicitud;
import com.chibchaweb.dominios.domain.SolicitudDominio;
import com.chibchaweb.dominios.domain.SolicitudTransferencia;
import com.chibchaweb.dominios.domain.Titular;

/**
 * DOM-07 Generar archivo XML. Arma el XML con el formato que espera el
 * registrador (figura 46), con sangría de dos espacios:
 * <pre>
 * &lt;solicitudDominio id="SD-0012" tipo="REGISTRO"&gt;
 *   &lt;dominio&gt;camilaherrera.com&lt;/dominio&gt;
 *   &lt;titular&gt;&lt;nombre/&gt;&lt;correo/&gt;&lt;/titular&gt;
 *   &lt;codigoAutorizacion/&gt;   (solo en transferencias)
 *   &lt;fechaEnvio&gt;2026-11-01T11:05:00&lt;/fechaEnvio&gt;
 * &lt;/solicitudDominio&gt;
 * </pre>
 */
@Component
public class GeneradorXmlSolicitudTexto implements GeneradorXmlSolicitud {

    /** 2026-11-01T11:05:00, siempre con segundos. */
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    @Override
    public String generar(SolicitudDominio solicitud) {
        Titular titular = Titular.de(solicitud.getSolicitante());
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<solicitudDominio id=\"").append(escapar(solicitud.numero()))
                .append("\" tipo=\"").append(solicitud.tipo().name()).append("\">\n");
        elemento(xml, 1, "dominio", solicitud.dominioATramitar());
        xml.append("  <titular>\n");
        elemento(xml, 2, "nombre", titular.nombre());
        elemento(xml, 2, "correo", titular.correo());
        xml.append("  </titular>\n");
        if (solicitud instanceof SolicitudTransferencia t) {
            elemento(xml, 1, "codigoAutorizacion", t.getCodigoAutorizacion());
        }
        elemento(xml, 1, "fechaEnvio", FECHA.format(solicitud.getFechaEnvio()));
        xml.append("</solicitudDominio>\n");
        return xml.toString();
    }

    private static void elemento(StringBuilder xml, int nivel, String nombre, String valor) {
        xml.append("  ".repeat(nivel)).append('<').append(nombre).append('>')
                .append(escapar(valor)).append("</").append(nombre).append(">\n");
    }

    static String escapar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&apos;");
    }
}
