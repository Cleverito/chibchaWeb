package com.chibchaweb.perfiles.service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.chibchaweb.perfiles.domain.Perfil;
import com.chibchaweb.perfiles.domain.TipoPerfil;
import com.chibchaweb.perfiles.dto.InhabilitarPerfilRequest;
import com.chibchaweb.perfiles.dto.PerfilAsociadoResponse;
import com.chibchaweb.perfiles.dto.PerfilClienteRequest;
import com.chibchaweb.perfiles.dto.PerfilDetalleResponse;
import com.chibchaweb.perfiles.dto.PerfilDistribuidorRequest;
import com.chibchaweb.perfiles.dto.PerfilEmpleadoRequest;
import com.chibchaweb.perfiles.dto.PerfilInhabilitadoResponse;
import com.chibchaweb.perfiles.dto.PerfilResumenResponse;
import com.chibchaweb.perfiles.dto.ResumenPerfilesResponse;
import com.chibchaweb.seguridad.domain.Usuario;

/**
 * Casos de uso del módulo de Perfiles: crear el perfil vacío (GDU-01) y la
 * gestión de perfiles de negocio del gestor (GDP-00 a GDP-12).
 *
 * <p>Este servicio no depende de UsuarioService: para suspender la cuenta al
 * inhabilitar el perfil usa directamente el objeto Usuario del perfil. Así
 * los servicios de los dos módulos no se llaman entre sí en círculo. La
 * tarjeta, el sitio web y el plan los registran los servicios de Pagos y
 * Hosting; aquí solo se coordinan, todo en una misma transacción.
 */
public interface PerfilService {

    /** GDU-01: perfil vacío del tipo que corresponde al rol, pendiente de completar. */
    Long crearPerfilVacio(Usuario usuario);

    Optional<PerfilAsociadoResponse> perfilDeUsuario(Long idUsuario);

    /** Perfiles de varias cuentas a la vez (idUsuario → perfil), para los listados. */
    Map<Long, PerfilAsociadoResponse> perfilesDeUsuarios(Collection<Long> idsUsuario);

    /** "Nivel 2" para un empleado de soporte técnico; null en los demás casos. */
    String detalleRol(Long idUsuario);

    /**
     * Inhabilita el perfil y suspende la cuenta asociada (decisión 13).
     * GDU-04 lo usa antes de eliminar la cuenta; el historial lo registra UsuarioService.
     */
    void inhabilitarPerfil(Long idPerfil);

    /** Panel principal del gestor: cifras y cuentas pendientes por completar. */
    ResumenPerfilesResponse resumenGestor();

    /**
     * Perfiles de un tipo, filtrados por nombre, documento, cargo o correo de
     * la cuenta. Primero los pendientes, luego por nombre.
     */
    List<PerfilResumenResponse> listarPerfiles(TipoPerfil tipo, String texto);

    /**
     * CONS-01, CONS-02 y CONS-03: un solo método con el tipo como parámetro.
     * El criterio es obligatorio y los perfiles sin completar no aparecen,
     * porque todavía no tienen datos que consultar.
     */
    List<PerfilResumenResponse> buscarPerfiles(TipoPerfil tipo, String criterio);

    /** CONS-04: detalle de solo lectura; no incluye el historial de modificaciones. */
    PerfilDetalleResponse consultarDetalleBusqueda(Long idPerfil);

    /** GDP-03, GDP-07 y GDP-11. */
    PerfilDetalleResponse consultarPerfil(Long idPerfil);

    /** GDP-01 Completar perfil de empleado. */
    PerfilDetalleResponse completarPerfilEmpleado(Long idPerfil, PerfilEmpleadoRequest solicitud, Long idGestor);

    /** GDP-02 Modificar perfil de empleado. */
    PerfilDetalleResponse modificarPerfilEmpleado(Long idPerfil, PerfilEmpleadoRequest solicitud, Long idGestor);

    /** GDP-05 Completar perfil de distribuidor, con la tarjeta para el pago de dominios. */
    PerfilDetalleResponse completarPerfilDistribuidor(Long idPerfil, PerfilDistribuidorRequest solicitud, Long idGestor);

    /** GDP-06 Modificar perfil de distribuidor; recalcula la categoría con los dominios tramitados. */
    PerfilDetalleResponse modificarPerfilDistribuidor(Long idPerfil, PerfilDistribuidorRequest solicitud, Long idGestor);

    /** GDP-09: el gestor completa el perfil de un cliente con su plan de hosting. */
    PerfilDetalleResponse completarPerfilCliente(Long idPerfil, PerfilClienteRequest solicitud, Long idGestor);

    /**
     * GDC-01: el cliente completa su propio perfil con su sitio web y su
     * tarjeta (GDC-04). El plan lo asigna el gestor de perfiles.
     */
    PerfilDetalleResponse completarPerfilPropio(Long idUsuario, PerfilClienteRequest solicitud);

    /** GDC-02: el cliente modifica su propio perfil; no puede cambiar su plan. */
    PerfilDetalleResponse modificarPerfilPropio(Long idUsuario, PerfilClienteRequest solicitud);

    /** GDC-03: el perfil del cliente que tiene la sesión. */
    PerfilDetalleResponse consultarPerfilPropio(Long idUsuario);

    /**
     * El perfil de una cuenta como objeto de dominio, para los módulos que
     * necesitan calcular o aplicar efectos sobre él (Pagos). Exige que esté activo.
     */
    <T extends Perfil> T obtenerPerfilActivo(Long idUsuario, Class<T> tipo);

    /** Guarda los cambios que otro módulo hizo sobre el perfil (por ejemplo, un pago aprobado). */
    void actualizarPerfil(Perfil perfil);

    /**
     * Los casos de uso del cliente toman el idUsuario del token y con él
     * obtienen su perfil; el cliente nunca envía un idPerfil.
     */
    Long obtenerIdPerfil(Long idUsuario);

    /** GDP-10 (y GDC-02): datos personales y, si llegan, plan, sitio web y tarjeta nueva. */
    PerfilDetalleResponse modificarPerfilCliente(Long idPerfil, PerfilClienteRequest solicitud, Long idGestor);

    /**
     * GDP-04, GDP-08 y GDP-12 "Eliminar perfil": el perfil queda inactivo y la
     * cuenta suspendida, con lo que sus sesiones dejan de servir (decisión 13).
     */
    PerfilInhabilitadoResponse inhabilitarPerfil(Long idPerfil, InhabilitarPerfilRequest solicitud, Long idGestor);
}
