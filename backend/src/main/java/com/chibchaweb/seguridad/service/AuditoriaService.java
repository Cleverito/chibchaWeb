package com.chibchaweb.seguridad.service;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

import com.chibchaweb.seguridad.domain.RegistroAuditoria;

/** Registra en el historial las operaciones importantes (RNF-AUD-01). Lo usan todos los módulos. */
public interface AuditoriaService {

    /**
     * @param idUsuario usuario que hizo la acción
     * @param accion    por ejemplo, ELIMINAR_USUARIO
     * @param entidad   por ejemplo, Usuario#15
     */
    RegistroAuditoria registrarAccion(Long idUsuario, String accion, String entidad, String detalle);

    /** Las últimas modificaciones de una entidad ("Perfil#12"), de la más reciente a la más antigua. */
    List<RegistroAuditoria> historial(String entidad);

    long contarAcciones(Collection<String> acciones, LocalDateTime desde);
}
