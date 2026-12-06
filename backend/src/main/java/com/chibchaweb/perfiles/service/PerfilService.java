package com.chibchaweb.perfiles.service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chibchaweb.comun.excepcion.RecursoNoEncontrado;
import com.chibchaweb.perfiles.domain.FabricaPerfil;
import com.chibchaweb.perfiles.domain.Perfil;
import com.chibchaweb.perfiles.domain.PerfilEmpleado;
import com.chibchaweb.perfiles.dto.PerfilAsociadoResponse;
import com.chibchaweb.perfiles.repository.PerfilRepository;
import com.chibchaweb.seguridad.domain.Usuario;

/**
 * Casos de uso del módulo de Perfiles.
 *
 * <p>Paso 1: crear el perfil vacío (GDU-01), consultar el perfil de una
 * cuenta para el administrador e inhabilitarlo (GDU-04). Completar,
 * modificar, buscar y consultar perfiles llegan en el paso 2.
 *
 * <p>Este servicio no depende de UsuarioService: para suspender la cuenta al
 * inhabilitar el perfil usa directamente el objeto Usuario del perfil. Así
 * los servicios de los dos módulos no se llaman entre sí en círculo.
 */
@Service
public class PerfilService {

    private final PerfilRepository perfilRepository;
    private final FabricaPerfil fabricaPerfil = new FabricaPerfil();

    public PerfilService(PerfilRepository perfilRepository) {
        this.perfilRepository = perfilRepository;
    }

    /** GDU-01: perfil vacío del tipo que corresponde al rol, pendiente de completar. */
    @Transactional
    public Long crearPerfilVacio(Usuario usuario) {
        Perfil perfil = fabricaPerfil.crearVacio(usuario);
        return perfilRepository.save(perfil).getIdPerfil();
    }

    @Transactional(readOnly = true)
    public Optional<PerfilAsociadoResponse> perfilDeUsuario(Long idUsuario) {
        return perfilRepository.buscarPorUsuario(idUsuario).map(PerfilService::aResumen);
    }

    /** Perfiles de varias cuentas a la vez (idUsuario → perfil), para los listados. */
    @Transactional(readOnly = true)
    public Map<Long, PerfilAsociadoResponse> perfilesDeUsuarios(Collection<Long> idsUsuario) {
        if (idsUsuario.isEmpty()) {
            return Map.of();
        }
        List<Perfil> perfiles = perfilRepository.buscarPorUsuarios(idsUsuario);
        return perfiles.stream().collect(Collectors.toMap(p -> p.getUsuario().getIdUsuario(),
                PerfilService::aResumen, (a, b) -> a));
    }

    /** "Nivel 2" para un empleado de soporte técnico; null en los demás casos. */
    @Transactional(readOnly = true)
    public String detalleRol(Long idUsuario) {
        return perfilRepository.buscarPorUsuario(idUsuario)
                .filter(PerfilEmpleado.class::isInstance)
                .map(PerfilEmpleado.class::cast)
                .map(PerfilEmpleado::descripcionNivel)
                .orElse(null);
    }

    /**
     * Inhabilita el perfil y suspende la cuenta asociada (decisión 13).
     * GDU-04 lo usa antes de eliminar la cuenta.
     */
    @Transactional
    public void inhabilitarPerfil(Long idPerfil) {
        Perfil perfil = perfilRepository.findById(idPerfil)
                .orElseThrow(() -> new RecursoNoEncontrado("El perfil no existe."));
        perfil.desactivar();
        perfil.getUsuario().suspender();
    }

    private static PerfilAsociadoResponse aResumen(Perfil perfil) {
        if (perfil instanceof PerfilEmpleado empleado) {
            return new PerfilAsociadoResponse(perfil.getIdPerfil(), perfil.tipo(), perfil.getEstado(),
                    perfil.getTitular(), empleado.getCargo(), empleado.getNivelSoporte());
        }
        return new PerfilAsociadoResponse(perfil.getIdPerfil(), perfil.tipo(), perfil.getEstado(),
                perfil.getTitular(), null, null);
    }
}
