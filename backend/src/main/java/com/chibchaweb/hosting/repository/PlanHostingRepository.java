package com.chibchaweb.hosting.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.chibchaweb.hosting.domain.NombrePlan;
import com.chibchaweb.hosting.domain.PlanHosting;

public interface PlanHostingRepository extends JpaRepository<PlanHosting, Long> {

    @Query("select p from PlanHosting p left join fetch p.tarifas where p.nombre = :nombre")
    Optional<PlanHosting> buscarPorNombre(@Param("nombre") NombrePlan nombre);
}
