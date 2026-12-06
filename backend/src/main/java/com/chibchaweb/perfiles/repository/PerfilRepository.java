package com.chibchaweb.perfiles.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.chibchaweb.perfiles.domain.Perfil;

public interface PerfilRepository extends JpaRepository<Perfil, Long> {

    @Query("select p from Perfil p where p.usuario.idUsuario = :idUsuario")
    Optional<Perfil> buscarPorUsuario(@Param("idUsuario") Long idUsuario);

    @Query("select p from Perfil p where p.usuario.idUsuario in :ids")
    List<Perfil> buscarPorUsuarios(@Param("ids") Collection<Long> idsUsuario);
}
