package com.chibchaweb.dominios.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.chibchaweb.dominios.domain.DominioTramitado;

public interface DominioTramitadoRepository extends JpaRepository<DominioTramitado, Long> {

    boolean existsByNombreDominio(String nombreDominio);
}
