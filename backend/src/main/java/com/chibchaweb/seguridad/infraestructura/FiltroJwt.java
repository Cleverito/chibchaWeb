package com.chibchaweb.seguridad.infraestructura;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import com.chibchaweb.seguridad.domain.GeneradorToken;
import com.chibchaweb.seguridad.domain.Usuario;
import com.chibchaweb.seguridad.repository.UsuarioRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Lee el token "Authorization: Bearer ..." de cada petición, lo valida y, si
 * la cuenta sigue activa, deja autenticado al usuario con su rol.
 *
 * <p>Como el usuario se vuelve a leer en cada petición, una cuenta suspendida
 * o eliminada pierde el acceso de inmediato aunque su token no haya vencido
 * ("invalidar sesión", GDU-04).
 *
 * <p>El principal de la autenticación es el idUsuario (Long); los
 * controladores lo reciben con {@code @AuthenticationPrincipal Long idUsuario}.
 */
public class FiltroJwt extends OncePerRequestFilter {

    private final GeneradorToken generadorToken;
    private final UsuarioRepository usuarioRepository;

    public FiltroJwt(GeneradorToken generadorToken, UsuarioRepository usuarioRepository) {
        this.generadorToken = generadorToken;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest peticion, HttpServletResponse respuesta,
                                    FilterChain cadena) throws ServletException, IOException {
        String encabezado = peticion.getHeader("Authorization");
        if (encabezado != null && encabezado.startsWith("Bearer ")) {
            try {
                Long idUsuario = generadorToken.validar(encabezado.substring(7));
                usuarioRepository.findById(idUsuario)
                        .filter(Usuario::estaActivo)
                        .ifPresent(this::autenticar);
            } catch (GeneradorToken.TokenInvalido e) {
                // token inválido: la petición sigue sin autenticar y las reglas de acceso la rechazan
                SecurityContextHolder.clearContext();
            }
        }
        cadena.doFilter(peticion, respuesta);
    }

    private void autenticar(Usuario usuario) {
        var autoridad = new SimpleGrantedAuthority("ROLE_" + usuario.getRol().name());
        var autenticacion = new UsernamePasswordAuthenticationToken(usuario.getIdUsuario(), null, List.of(autoridad));
        SecurityContextHolder.getContext().setAuthentication(autenticacion);
    }
}
