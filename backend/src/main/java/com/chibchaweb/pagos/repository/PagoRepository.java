package com.chibchaweb.pagos.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.chibchaweb.pagos.domain.EstadoPago;
import com.chibchaweb.pagos.domain.Pago;
import com.chibchaweb.pagos.domain.PagoDominios;

public interface PagoRepository extends JpaRepository<Pago, Long> {

    /** Pagos del mismo medio de pago en un estado desde una fecha (para no cobrar dos veces). */
    @Query("select count(p) from Pago p where p.idMedioPago = :idMedioPago and p.estado = :estado and p.fecha >= :desde")
    long contarPorMedioYEstado(@Param("idMedioPago") Long idMedioPago, @Param("estado") EstadoPago estado,
                               @Param("desde") LocalDateTime desde);

    /** Pagos de dominios en un estado dentro de [desde, hasta), con su distribuidor (COM-01). */
    @Query("select p from PagoDominios p join fetch p.distribuidor where p.estado = :estado"
            + " and p.fecha >= :desde and p.fecha < :hasta order by p.fecha")
    List<PagoDominios> buscarPagosDominios(@Param("estado") EstadoPago estado, @Param("desde") LocalDateTime desde,
                                           @Param("hasta") LocalDateTime hasta);
}
