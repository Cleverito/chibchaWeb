package com.chibchaweb.hosting.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chibchaweb.comun.excepcion.ErrorNegocio;
import com.chibchaweb.comun.excepcion.RecursoNoEncontrado;
import com.chibchaweb.hosting.domain.SitioWeb;
import com.chibchaweb.hosting.dto.SitioWebRequest;
import com.chibchaweb.hosting.dto.SitioWebResponse;
import com.chibchaweb.hosting.repository.SitioWebRepository;

/** Sitios web de los clientes. Lo usan Perfiles (completar y modificar el perfil del cliente) y Soporte. */
@Service
public class SitioWebService {

    private final SitioWebRepository sitioWebRepository;

    public SitioWebService(SitioWebRepository sitioWebRepository) {
        this.sitioWebRepository = sitioWebRepository;
    }

    @Transactional
    public Long registrarSitio(Long idPerfilCliente, SitioWebRequest solicitud) {
        exigirDominioLibre(solicitud.nombreDominio(), null);
        SitioWeb sitio = new SitioWeb(idPerfilCliente, solicitud.nombreDominio(), solicitud.plataforma());
        return sitioWebRepository.save(sitio).getIdSitio();
    }

    @Transactional
    public void modificarSitio(Long idSitio, SitioWebRequest solicitud) {
        SitioWeb sitio = sitioWebRepository.findById(idSitio)
                .orElseThrow(() -> new RecursoNoEncontrado("El sitio web no existe."));
        exigirDominioLibre(solicitud.nombreDominio(), idSitio);
        sitio.cambiarDatos(solicitud.nombreDominio(), solicitud.plataforma());
        sitioWebRepository.save(sitio);
    }

    @Transactional(readOnly = true)
    public List<SitioWebResponse> listarSitios(Long idPerfilCliente) {
        return sitioWebRepository.findByIdPerfilClienteOrderByIdSitio(idPerfilCliente).stream()
                .map(s -> new SitioWebResponse(s.getIdSitio(), s.getNombreDominio(), s.getPlataforma(), s.getEstado()))
                .toList();
    }

    /** Para Soporte (TICK-01): el sitio afectado; null si no existe. */
    @Transactional(readOnly = true)
    public SitioWeb obtenerSitio(Long idSitio) {
        return idSitio == null ? null : sitioWebRepository.findById(idSitio).orElse(null);
    }

    private void exigirDominioLibre(String nombreDominio, Long idSitioPropio) {
        String dominio = SitioWeb.normalizarDominio(nombreDominio);
        sitioWebRepository.findByNombreDominio(dominio)
                .filter(otro -> !otro.getIdSitio().equals(idSitioPropio))
                .ifPresent(otro -> {
                    throw new ErrorNegocio("DOMINIO_EN_USO", "El dominio " + dominio
                            + " ya está registrado para otro sitio web.", java.util.Map.of("dominio", dominio));
                });
    }
}
