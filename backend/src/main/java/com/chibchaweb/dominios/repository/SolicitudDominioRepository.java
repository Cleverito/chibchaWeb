package com.chibchaweb.dominios.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.chibchaweb.dominios.domain.EstadoSolicitud;
import com.chibchaweb.dominios.domain.SolicitudDominio;

public interface SolicitudDominioRepository extends JpaRepository<SolicitudDominio, Long> {

    List<SolicitudDominio> findAllByOrderByFechaSolicitudDesc();

    List<SolicitudDominio> findByEstadoOrderByFechaSolicitudDesc(EstadoSolicitud estado);

    long countByEstado(EstadoSolicitud estado);

    @Query("select count(s) from SolicitudRegistro s where s.estado = :estado")
    long contarRegistros(@Param("estado") EstadoSolicitud estado);

    @Query("select count(s) from SolicitudTransferencia s where s.estado = :estado")
    long contarTransferencias(@Param("estado") EstadoSolicitud estado);

    long countByEstadoAndFechaEnvioGreaterThanEqual(EstadoSolicitud estado, LocalDateTime desde);

}
