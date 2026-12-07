package com.chibchaweb.seguridad.service;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chibchaweb.comun.excepcion.ErrorNegocio;
import com.chibchaweb.perfiles.service.PerfilService;
import com.chibchaweb.seguridad.domain.CodificadorContrasena;
import com.chibchaweb.seguridad.domain.EstadoUsuario;
import com.chibchaweb.seguridad.domain.GeneradorToken;
import com.chibchaweb.seguridad.domain.Usuario;
import com.chibchaweb.seguridad.dto.LoginRequest;
import com.chibchaweb.seguridad.dto.SesionResponse;
import com.chibchaweb.seguridad.repository.UsuarioRepository;

/** Implementación de {@link AutenticacionService}. */
@Service
public class AutenticacionServiceImpl implements AutenticacionService {

    private final UsuarioRepository usuarioRepository;
    private final CodificadorContrasena codificador;
    private final GeneradorToken generadorToken;
    private final AuditoriaService auditoriaService;
    private final PerfilService perfilService;

    public AutenticacionServiceImpl(UsuarioRepository usuarioRepository, CodificadorContrasena codificador,
                                GeneradorToken generadorToken, AuditoriaService auditoriaService,
                                PerfilService perfilService) {
        this.usuarioRepository = usuarioRepository;
        this.codificador = codificador;
        this.generadorToken = generadorToken;
        this.auditoriaService = auditoriaService;
        this.perfilService = perfilService;
    }

    /**
     * Orden: buscar por correo → revisar estado y bloqueo → verificar la
     * contraseña → contar el fallo o reiniciar intentos → generar el token.
     *
     * <p>noRollbackFor: cuando la contraseña es incorrecta se lanza un error,
     * pero el intento fallido sí debe quedar guardado.
     */
    @Transactional(noRollbackFor = ErrorNegocio.class)
    @Override
    public SesionResponse iniciarSesion(LoginRequest solicitud) {
        Usuario usuario = usuarioRepository.buscarPorCorreo(solicitud.correo())
                .filter(u -> u.getEstado() != EstadoUsuario.ELIMINADO)
                .orElseThrow(() -> credencialesInvalidas(null));

        LocalDateTime ahora = LocalDateTime.now();
        if (usuario.estaBloqueadoTemporalmente(ahora)) {
            throw cuentaBloqueada(usuario, ahora);
        }
        if (!usuario.estaActivo()) {
            throw new ErrorNegocio("CUENTA_SUSPENDIDA",
                    "Tu cuenta está suspendida. Comunícate con el administrador de ChibchaWeb.");
        }
        if (!usuario.verificarContrasena(solicitud.contrasena(), codificador)) {
            usuario.registrarIntentoFallido(ahora);
            usuarioRepository.save(usuario);
            if (usuario.estaBloqueadoTemporalmente(ahora)) {
                throw cuentaBloqueada(usuario, ahora);
            }
            throw credencialesInvalidas(usuario.intentosRestantes());
        }

        usuario.reiniciarIntentos();
        usuario.registrarAcceso();
        usuarioRepository.save(usuario);
        auditoriaService.registrarAccion(usuario.getIdUsuario(), "INICIAR_SESION",
                "Usuario#" + usuario.getIdUsuario(), null);

        return new SesionResponse(generadorToken.generar(usuario), usuario.getRol(), usuario.getIdUsuario(),
                usuario.getNombreMostrado(), perfilService.detalleRol(usuario.getIdUsuario()));
    }

    private static ErrorNegocio credencialesInvalidas(Integer intentosRestantes) {
        Map<String, Object> datos = intentosRestantes == null
                ? Map.of()
                : Map.of("intentosRestantes", intentosRestantes, "maxIntentos", Usuario.MAX_INTENTOS,
                         "minutosBloqueo", Usuario.MINUTOS_BLOQUEO);
        return new ErrorNegocio("CREDENCIALES_INVALIDAS", "Verifica tus credenciales e inténtalo de nuevo.", datos);
    }

    static ErrorNegocio cuentaBloqueada(Usuario usuario, LocalDateTime ahora) {
        return new ErrorNegocio("CUENTA_BLOQUEADA",
                "Superaste el número de " + Usuario.MAX_INTENTOS + " intentos fallidos.",
                Map.of("segundosRestantes", usuario.segundosDeBloqueo(ahora),
                       "maxIntentos", Usuario.MAX_INTENTOS));
    }
}
