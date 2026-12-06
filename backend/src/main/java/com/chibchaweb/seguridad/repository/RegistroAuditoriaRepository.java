package com.chibchaweb.seguridad.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.chibchaweb.seguridad.domain.RegistroAuditoria;

public interface RegistroAuditoriaRepository extends JpaRepository<RegistroAuditoria, Long> {
}
