package com.chibchaweb.perfiles.service;

import com.chibchaweb.perfiles.dto.PerfilClienteRequest;
import com.chibchaweb.perfiles.dto.PerfilDetalleResponse;
import com.chibchaweb.seguridad.service.UsuarioService;

/**
 * GDC-01 a GDC-03: el cliente sobre su propio perfil. Además de llamar a
 * PerfilService, cuenta los intentos fallidos de tarjeta con el contador de
 * la cuenta (decisión 6): tras 5 rechazos la cuenta queda bloqueada 5 minutos.
 *
 * <p>No es transaccional a propósito: el perfil se guarda en la transacción
 * de PerfilService (que se deshace si la tarjeta se rechaza) y el intento
 * fallido en una transacción aparte de UsuarioService, para que sí quede.
 */
public interface PerfilClienteService {

    PerfilDetalleResponse consultarPerfil(Long idUsuario);

    PerfilDetalleResponse completarPerfil(Long idUsuario, PerfilClienteRequest solicitud);

    PerfilDetalleResponse modificarPerfil(Long idUsuario, PerfilClienteRequest solicitud);
}
