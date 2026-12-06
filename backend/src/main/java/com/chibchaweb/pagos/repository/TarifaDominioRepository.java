package com.chibchaweb.pagos.repository;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.chibchaweb.pagos.domain.TarifaDominio;

public interface TarifaDominioRepository extends JpaRepository<TarifaDominio, Long> {

    Optional<TarifaDominio> findFirstByVigenteDesdeLessThanEqualOrderByVigenteDesdeDesc(LocalDate fecha);

    /** La tarifa vigente hoy. */
    default Optional<TarifaDominio> vigente() {
        return findFirstByVigenteDesdeLessThanEqualOrderByVigenteDesdeDesc(LocalDate.now());
    }
}
