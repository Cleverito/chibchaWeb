package com.chibchaweb.perfiles.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.chibchaweb.perfiles.domain.Perfil;
import com.chibchaweb.perfiles.domain.TipoDocumento;
import com.chibchaweb.seguridad.domain.EstadoUsuario;

public interface PerfilRepository extends JpaRepository<Perfil, Long> {

    @Query("select p from Perfil p where p.usuario.idUsuario = :idUsuario")
    Optional<Perfil> buscarPorUsuario(@Param("idUsuario") Long idUsuario);

    @Query("select p from Perfil p where p.usuario.idUsuario in :ids")
    List<Perfil> buscarPorUsuarios(@Param("ids") Collection<Long> idsUsuario);

    /** Perfiles con su cuenta, sin los de cuentas eliminadas por el administrador. */
    @Query("select p from Perfil p join fetch p.usuario u where u.estado <> :eliminado order by p.fechaCreacion desc")
    List<Perfil> buscarDeCuentasNoEliminadas(@Param("eliminado") EstadoUsuario eliminado);

    default List<Perfil> listarVisibles() {
        return buscarDeCuentasNoEliminadas(EstadoUsuario.ELIMINADO);
    }

    /** "¿El empleado, distribuidor o cliente ya existe en el sistema?" */
    @Query("select count(p) from Perfil p where p.datosPerfil.tipoDocumento = :tipo"
            + " and p.datosPerfil.numeroDocumento = :numero and p.idPerfil <> :idPerfil")
    long contarOtrosConDocumento(@Param("tipo") TipoDocumento tipo, @Param("numero") String numero,
                                 @Param("idPerfil") Long idPerfil);

    default boolean existeOtroConDocumento(TipoDocumento tipo, String numero, Long idPerfil) {
        return contarOtrosConDocumento(tipo, numero, idPerfil) > 0;
    }
}
