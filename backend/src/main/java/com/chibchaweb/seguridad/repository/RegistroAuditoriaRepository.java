package com.chibchaweb.seguridad.repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.chibchaweb.seguridad.domain.RegistroAuditoria;

public interface RegistroAuditoriaRepository extends JpaRepository<RegistroAuditoria, Long> {

    List<RegistroAuditoria> findTop10ByEntidadAfectadaOrderByFechaHoraDesc(String entidadAfectada);

    long countByAccionInAndFechaHoraGreaterThanEqual(Collection<String> acciones, LocalDateTime desde);
}
