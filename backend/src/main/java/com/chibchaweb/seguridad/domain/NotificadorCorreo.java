package com.chibchaweb.seguridad.domain;

/**
 * Puerto (Adapter): envía correos a los usuarios (decisiones 1 y 10).
 * En la simulación lo implementa una clase que escribe el correo en la consola.
 */
public interface NotificadorCorreo {

    void enviar(String destinatario, String asunto, String mensaje);
}
