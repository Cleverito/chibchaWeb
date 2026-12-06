package com.chibchaweb.seguridad.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chibchaweb.comun.excepcion.ErrorNegocio;
import com.chibchaweb.seguridad.domain.CodificadorContrasena;
import com.chibchaweb.seguridad.domain.NotificadorCorreo;
import com.chibchaweb.seguridad.domain.TokenRecuperacion;
import com.chibchaweb.seguridad.domain.Usuario;
import com.chibchaweb.seguridad.repository.TokenRecuperacionRepository;
import com.chibchaweb.seguridad.repository.UsuarioRepository;

/**
 * AUTH-03 Recuperar contraseña, en tres pasos: solicitar el código,
 * verificarlo y restablecer la contraseña. Es el único servicio que cambia
 * contraseñas (decisión 11).
 */
@Service
public class RecuperacionContrasenaService {

    private static final SecureRandom AZAR = new SecureRandom();

    private final UsuarioRepository usuarioRepository;
    private final TokenRecuperacionRepository tokenRepository;
    private final CodificadorContrasena codificador;
    private final NotificadorCorreo notificadorCorreo;
    private final AuditoriaService auditoriaService;

    public RecuperacionContrasenaService(UsuarioRepository usuarioRepository,
                                         TokenRecuperacionRepository tokenRepository,
                                         CodificadorContrasena codificador, NotificadorCorreo notificadorCorreo,
                                         AuditoriaService auditoriaService) {
        this.usuarioRepository = usuarioRepository;
        this.tokenRepository = tokenRepository;
        this.codificador = codificador;
        this.notificadorCorreo = notificadorCorreo;
        this.auditoriaService = auditoriaService;
    }

    /**
     * Paso 1. Si el correo no está registrado no se hace nada, pero la
     * respuesta es la misma: así nadie puede averiguar qué correos existen.
     */
    @Transactional
    public void solicitarRecuperacion(String correo) {
        usuarioRepository.buscarPorCorreo(correo)
                .filter(u -> !u.estaEliminado())
                .ifPresent(this::enviarCodigo);
    }

    /** Paso 2. Cada código incorrecto cuenta como intento fallido (decisión 3). */
    @Transactional(noRollbackFor = ErrorNegocio.class)
    public Boolean verificarCodigo(String correo, String codigo) {
        validarCodigo(correo, codigo);
        return true;
    }

    /** Paso 3. Vuelve a comprobar el código, revisa los requisitos y cambia la contraseña. */
    @Transactional(noRollbackFor = ErrorNegocio.class)
    public void restablecerContrasena(String correo, String codigo, String nuevaContrasena) {
        TokenRecuperacion token = validarCodigo(correo, codigo);
        Usuario usuario = token.getUsuario();
        usuario.cambiarContrasena(nuevaContrasena, codificador);
        usuario.reiniciarIntentos();
        token.marcarUsado();
        usuarioRepository.save(usuario);
        tokenRepository.save(token);
        auditoriaService.registrarAccion(usuario.getIdUsuario(), "RESTABLECER_CONTRASENA",
                "Usuario#" + usuario.getIdUsuario(), null);
    }

    private void enviarCodigo(Usuario usuario) {
        // un código nuevo anula los anteriores
        tokenRepository.findByUsuarioAndUsadoFalse(usuario).forEach(TokenRecuperacion::marcarUsado);
        String codigo = String.format("%06d", AZAR.nextInt(1_000_000));
        tokenRepository.save(TokenRecuperacion.generar(usuario, codigo, codificador,
                TokenRecuperacion.MINUTOS_VIGENCIA));
        notificadorCorreo.enviar(usuario.getCorreo(), "Código para recuperar tu contraseña de ChibchaWeb",
                "Hola, " + usuario.getNombreMostrado() + ".\n\n"
                + "Tu código de verificación es: " + codigo + "\n"
                + "Vence en " + TokenRecuperacion.MINUTOS_VIGENCIA + " minutos.\n\n"
                + "Si no pediste este código, ignora este correo.");
    }

    private TokenRecuperacion validarCodigo(String correo, String codigo) {
        Usuario usuario = usuarioRepository.buscarPorCorreo(correo)
                .filter(u -> !u.estaEliminado())
                .orElseThrow(RecuperacionContrasenaService::codigoInvalido);

        LocalDateTime ahora = LocalDateTime.now();
        if (usuario.estaBloqueadoTemporalmente(ahora)) {
            throw AutenticacionService.cuentaBloqueada(usuario, ahora);
        }
        var token = tokenRepository.buscarVigentePorUsuario(usuario)
                .filter(t -> t.coincide(codigo, codificador));
        if (token.isEmpty()) {
            usuario.registrarIntentoFallido(ahora);
            usuarioRepository.save(usuario);
            if (usuario.estaBloqueadoTemporalmente(ahora)) {
                throw AutenticacionService.cuentaBloqueada(usuario, ahora);
            }
            throw codigoInvalido();
        }
        return token.get();
    }

    private static ErrorNegocio codigoInvalido() {
        return new ErrorNegocio("CODIGO_INVALIDO",
                "El código ingresado no coincide o ya expiró. Revisa el correo o solicita un código nuevo.");
    }
}
