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

/** Implementación de {@link PerfilClienteService}. */
@Service
public class PerfilClienteServiceImpl implements PerfilClienteService {

    private final PerfilService perfilService;
    private final UsuarioService usuarioService;

    public PerfilClienteServiceImpl(PerfilService perfilService, UsuarioService usuarioService) {
        this.perfilService = perfilService;
        this.usuarioService = usuarioService;
    }

    @Override
    public PerfilDetalleResponse consultarPerfil(Long idUsuario) {
        return perfilService.consultarPerfilPropio(idUsuario);
    }

    @Override
    public PerfilDetalleResponse completarPerfil(Long idUsuario, PerfilClienteRequest solicitud) {
        return conIntentos(idUsuario, () -> perfilService.completarPerfilPropio(idUsuario, solicitud));
    }

    @Override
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
