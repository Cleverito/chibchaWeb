package com.chibchaweb.seguridad.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.chibchaweb.seguridad.domain.TokenRecuperacion;
import com.chibchaweb.seguridad.domain.Usuario;

public interface TokenRecuperacionRepository extends JpaRepository<TokenRecuperacion, Long> {

    List<TokenRecuperacion> findByUsuarioAndUsadoFalse(Usuario usuario);

    /** El código más reciente que todavía sirve. */
    default Optional<TokenRecuperacion> buscarVigentePorUsuario(Usuario usuario) {
        return findByUsuarioAndUsadoFalse(usuario).stream()
                .filter(TokenRecuperacion::estaVigente)
                .max((a, b) -> a.getFechaExpiracion().compareTo(b.getFechaExpiracion()));
    }
}
