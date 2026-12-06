package com.chibchaweb.dominios.domain;

/**
 * Puerto del Adapter que convierte una solicitud al XML que pide el
 * registrador de dominios externo (DOM-07). El dominio no sabe cómo se
 * arma el XML; la implementación está en infraestructura.
 */
public interface GeneradorXmlSolicitud {

    String generar(SolicitudDominio solicitud);
}
