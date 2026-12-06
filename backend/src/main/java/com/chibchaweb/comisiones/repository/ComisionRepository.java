package com.chibchaweb.comisiones.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.chibchaweb.comisiones.domain.Comision;

public interface ComisionRepository extends JpaRepository<Comision, Long> {

    /** Comisiones ya registradas del periodo (evita pagar dos veces la misma). */
    @Query("select c from Comision c join fetch c.distribuidor where c.periodoInicio = :inicio and c.periodoFin = :fin")
    List<Comision> buscarDelPeriodo(@Param("inicio") LocalDate periodoInicio, @Param("fin") LocalDate periodoFin);
}
