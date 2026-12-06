package com.chibchaweb.seguridad.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.chibchaweb.seguridad.domain.EstadoUsuario;
import com.chibchaweb.seguridad.domain.RolUsuario;
import com.chibchaweb.seguridad.domain.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByCorreo(String correo);

    /** Cuentas visibles (no eliminadas), de la más reciente a la más antigua. */
    List<Usuario> findByEstadoNotOrderByFechaCreacionDesc(EstadoUsuario estado);

    boolean existsByRol(RolUsuario rol);

    /** AUTH-02 y AUTH-03: el usuario es el correo (decisión 4). */
    default Optional<Usuario> buscarPorCorreo(String correo) {
        return findByCorreo(Usuario.normalizarCorreo(correo));
    }

    default List<Usuario> listarVisibles() {
        return findByEstadoNotOrderByFechaCreacionDesc(EstadoUsuario.ELIMINADO);
    }
}
