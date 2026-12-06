package com.chibchaweb.seguridad.service;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chibchaweb.seguridad.domain.RegistroAuditoria;
import com.chibchaweb.seguridad.repository.RegistroAuditoriaRepository;
import com.chibchaweb.seguridad.repository.UsuarioRepository;

/** Registra en el historial las operaciones importantes (RNF-AUD-01). Lo usan todos los módulos. */
@Service
public class AuditoriaService {

    private final RegistroAuditoriaRepository registroAuditoriaRepository;
    private final UsuarioRepository usuarioRepository;

    public AuditoriaService(RegistroAuditoriaRepository registroAuditoriaRepository,
                            UsuarioRepository usuarioRepository) {
        this.registroAuditoriaRepository = registroAuditoriaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * @param idUsuario usuario que hizo la acción
     * @param accion    por ejemplo, ELIMINAR_USUARIO
     * @param entidad   por ejemplo, Usuario#15
     */
    @Transactional
    public RegistroAuditoria registrarAccion(Long idUsuario, String accion, String entidad, String detalle) {
        var usuario = usuarioRepository.getReferenceById(idUsuario);
        return registroAuditoriaRepository.save(RegistroAuditoria.crear(usuario, accion, entidad, detalle));
    }

    /** Las últimas modificaciones de una entidad ("Perfil#12"), de la más reciente a la más antigua. */
    @Transactional(readOnly = true)
    public List<RegistroAuditoria> historial(String entidad) {
        return registroAuditoriaRepository.findTop10ByEntidadAfectadaOrderByFechaHoraDesc(entidad);
    }

    @Transactional(readOnly = true)
    public long contarAcciones(Collection<String> acciones, LocalDateTime desde) {
        return registroAuditoriaRepository.countByAccionInAndFechaHoraGreaterThanEqual(acciones, desde);
    }
}
