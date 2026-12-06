package com.chibchaweb.perfiles.service;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import org.springframework.stereotype.Service;

import com.chibchaweb.comun.excepcion.ErrorNegocio;
import com.chibchaweb.perfiles.dto.PerfilClienteRequest;
import com.chibchaweb.perfiles.dto.PerfilDetalleResponse;
import com.chibchaweb.seguridad.domain.Usuario;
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
@Service
public class PerfilClienteService {

    private final PerfilService perfilService;
    private final UsuarioService usuarioService;

    public PerfilClienteService(PerfilService perfilService, UsuarioService usuarioService) {
        this.perfilService = perfilService;
        this.usuarioService = usuarioService;
    }

    public PerfilDetalleResponse consultarPerfil(Long idUsuario) {
        return perfilService.consultarPerfilPropio(idUsuario);
    }

    public PerfilDetalleResponse completarPerfil(Long idUsuario, PerfilClienteRequest solicitud) {
        return conIntentos(idUsuario, () -> perfilService.completarPerfilPropio(idUsuario, solicitud));
    }

    public PerfilDetalleResponse modificarPerfil(Long idUsuario, PerfilClienteRequest solicitud) {
        return conIntentos(idUsuario, () -> perfilService.modificarPerfilPropio(idUsuario, solicitud));
    }

    private PerfilDetalleResponse conIntentos(Long idUsuario, Supplier<PerfilDetalleResponse> operacion) {
        usuarioService.exigirSinBloqueo(idUsuario);
        try {
            return operacion.get();
        } catch (ErrorNegocio error) {
            if (!"TARJETA_RECHAZADA".equals(error.getCodigo())) {
                throw error;
            }
            int restantes = usuarioService.registrarIntentoFallido(idUsuario);
            Map<String, Object> datos = new HashMap<>(error.getDatos());
            datos.put("intentosRestantes", restantes);
            datos.put("maxIntentos", Usuario.MAX_INTENTOS);
            datos.put("minutosBloqueo", Usuario.MINUTOS_BLOQUEO);
            throw new ErrorNegocio(error.getCodigo(), error.getMessage(), datos);
        }
    }
}
