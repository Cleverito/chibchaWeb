package com.chibchaweb.pagos.repository;

import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.chibchaweb.pagos.domain.EstadoPago;
import com.chibchaweb.pagos.domain.Pago;

public interface PagoRepository extends JpaRepository<Pago, Long> {

    /** Pagos del mismo medio de pago en un estado desde una fecha (para no cobrar dos veces). */
    @Query("select count(p) from Pago p where p.idMedioPago = :idMedioPago and p.estado = :estado and p.fecha >= :desde")
    long contarPorMedioYEstado(@Param("idMedioPago") Long idMedioPago, @Param("estado") EstadoPago estado,
                               @Param("desde") LocalDateTime desde);
}
