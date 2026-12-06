package com.chibchaweb.hosting.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.chibchaweb.hosting.domain.SitioWeb;

public interface SitioWebRepository extends JpaRepository<SitioWeb, Long> {

    List<SitioWeb> findByIdPerfilClienteOrderByIdSitio(Long idPerfilCliente);

    Optional<SitioWeb> findByNombreDominio(String nombreDominio);
}
