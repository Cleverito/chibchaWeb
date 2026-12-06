package com.chibchaweb.seguridad.infraestructura;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.chibchaweb.seguridad.domain.NotificadorCorreo;

/**
 * Adaptador simulado de NotificadorCorreo: en lugar de enviar el correo,
 * lo escribe en la consola del backend. Ahí se leen el código de
 * recuperación (AUTH-03) y la contraseña temporal (GDU-01).
 */
@Component
public class NotificadorCorreoSimulado implements NotificadorCorreo {

    private static final Logger log = LoggerFactory.getLogger(NotificadorCorreoSimulado.class);

    @Override
    public void enviar(String destinatario, String asunto, String mensaje) {
        log.info("""

                ==================== CORREO SIMULADO ====================
                Para:    {}
                Asunto:  {}

                {}
                =========================================================""", destinatario, asunto, mensaje);
    }
}
