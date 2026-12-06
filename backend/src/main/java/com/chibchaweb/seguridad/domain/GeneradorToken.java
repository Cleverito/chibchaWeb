package com.chibchaweb.seguridad.domain;

/**
 * Puerto (Adapter): genera y valida el token de sesión (JWT) del usuario.
 */
public interface GeneradorToken {

    /** Crea un token firmado para el usuario. */
    String generar(Usuario usuario);

    /**
     * Comprueba la firma y la vigencia del token.
     *
     * @return el idUsuario del token
     * @throws TokenInvalido si el token es falso, está alterado o venció
     */
    Long validar(String token);

    /** Horas que dura una sesión. */
    int horasVigencia();

    /** El token no es válido. */
    class TokenInvalido extends RuntimeException {
        public TokenInvalido(String mensaje) {
            super(mensaje);
        }
    }
}
