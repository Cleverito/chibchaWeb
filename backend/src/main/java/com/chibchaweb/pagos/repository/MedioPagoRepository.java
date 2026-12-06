package com.chibchaweb.pagos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.chibchaweb.pagos.domain.MedioPago;

public interface MedioPagoRepository extends JpaRepository<MedioPago, Long> {

    List<MedioPago> findByIdPerfilOrderByIdMedioPagoDesc(Long idPerfil);

    List<MedioPago> findByIdPerfilAndActivoTrue(Long idPerfil);
}
