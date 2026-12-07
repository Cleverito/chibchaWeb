package com.chibchaweb.hosting.service;

import java.util.List;

import com.chibchaweb.hosting.domain.SitioWeb;
import com.chibchaweb.hosting.dto.SitioWebRequest;
import com.chibchaweb.hosting.dto.SitioWebResponse;

/** Sitios web de los clientes. Lo usan Perfiles (completar y modificar el perfil del cliente) y Soporte. */
public interface SitioWebService {

    Long registrarSitio(Long idPerfilCliente, SitioWebRequest solicitud);

    void modificarSitio(Long idSitio, SitioWebRequest solicitud);

    List<SitioWebResponse> listarSitios(Long idPerfilCliente);

    /** Para Soporte (TICK-01): el sitio afectado; null si no existe. */
    SitioWeb obtenerSitio(Long idSitio);
}
