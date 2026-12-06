package com.chibchaweb.comisiones.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.chibchaweb.comisiones.domain.Cheque;

public interface ChequeRepository extends JpaRepository<Cheque, Long> {

    @Query("select ch from Cheque ch join fetch ch.comision c where c.periodoInicio = :inicio and c.periodoFin = :fin")
    List<Cheque> buscarDelPeriodo(@Param("inicio") LocalDate periodoInicio, @Param("fin") LocalDate periodoFin);
}
