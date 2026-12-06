package com.chibchaweb.seguridad.service;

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
}
