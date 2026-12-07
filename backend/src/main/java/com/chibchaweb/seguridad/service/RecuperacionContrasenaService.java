package com.chibchaweb.seguridad.service;

/**
 * AUTH-03 Recuperar contraseña, en tres pasos: solicitar el código,
 * verificarlo y restablecer la contraseña. Es el único servicio que cambia
 * contraseñas (decisión 11).
 */
public interface RecuperacionContrasenaService {

    /**
     * Paso 1. Si el correo no está registrado no se hace nada, pero la
     * respuesta es la misma: así nadie puede averiguar qué correos existen.
     */
    void solicitarRecuperacion(String correo);

    /** Paso 2. Cada código incorrecto cuenta como intento fallido (decisión 3). */
    Boolean verificarCodigo(String correo, String codigo);

    /** Paso 3. Vuelve a comprobar el código, revisa los requisitos y cambia la contraseña. */
    void restablecerContrasena(String correo, String codigo, String nuevaContrasena);
}
