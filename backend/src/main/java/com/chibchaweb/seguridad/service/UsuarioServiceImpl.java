package com.chibchaweb.seguridad.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.chibchaweb.comun.excepcion.ErrorNegocio;
import com.chibchaweb.comun.excepcion.RecursoNoEncontrado;
import com.chibchaweb.perfiles.domain.EstadoPerfil;
import com.chibchaweb.perfiles.dto.PerfilAsociadoResponse;
import com.chibchaweb.perfiles.service.PerfilService;
import com.chibchaweb.seguridad.domain.CodificadorContrasena;
import com.chibchaweb.seguridad.domain.EstadoUsuario;
import com.chibchaweb.seguridad.domain.GeneradorToken;
import com.chibchaweb.seguridad.domain.NotificadorCorreo;
import com.chibchaweb.seguridad.domain.RegistroAuditoria;
import com.chibchaweb.seguridad.domain.RolUsuario;
import com.chibchaweb.seguridad.domain.Usuario;
import com.chibchaweb.seguridad.dto.ModificarUsuarioRequest;
import com.chibchaweb.seguridad.dto.RegistrarUsuarioRequest;
import com.chibchaweb.seguridad.dto.ResumenUsuariosResponse;
import com.chibchaweb.seguridad.dto.UsuarioCreadoResponse;
import com.chibchaweb.seguridad.dto.UsuarioEliminadoResponse;
import com.chibchaweb.seguridad.dto.UsuarioResponse;
import com.chibchaweb.seguridad.repository.UsuarioRepository;

/** Implementación de {@link UsuarioService}. */
@Service
public class UsuarioServiceImpl implements UsuarioService {

    private static final int CUENTAS_RECIENTES = 3;

    private final UsuarioRepository usuarioRepository;
    private final CodificadorContrasena codificador;
    private final NotificadorCorreo notificadorCorreo;
    private final GeneradorToken generadorToken;
    private final AuditoriaService auditoriaService;
    private final PerfilService perfilService;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository, CodificadorContrasena codificador,
                          NotificadorCorreo notificadorCorreo, GeneradorToken generadorToken,
                          AuditoriaService auditoriaService, PerfilService perfilService) {
        this.usuarioRepository = usuarioRepository;
        this.codificador = codificador;
        this.notificadorCorreo = notificadorCorreo;
        this.generadorToken = generadorToken;
        this.auditoriaService = auditoriaService;
        this.perfilService = perfilService;
    }

    // ------------------------------------------------------------------ GDU-01

    /**
     * Crea la cuenta con una contraseña temporal, crea su perfil vacío y le
     * envía las credenciales por correo.
     */
    @Transactional
    @Override
    public UsuarioCreadoResponse registrarUsuario(RegistrarUsuarioRequest solicitud, Long idAdministrador) {
        String correo = Usuario.normalizarCorreo(solicitud.correo());
        if (usuarioRepository.buscarPorCorreo(correo).isPresent()) {
            throw new ErrorNegocio("CORREO_EN_USO", "Ya hay una cuenta registrada con el correo " + correo
                    + ". Usa otro correo para crear la cuenta.", Map.of("correo", correo));
        }
        String contrasenaTemporal = Usuario.generarContrasenaTemporal();
        Usuario usuario = usuarioRepository.save(new Usuario(correo, solicitud.nombreMostrado(), solicitud.rol(),
                codificador.codificar(contrasenaTemporal)));
        perfilService.crearPerfilVacio(usuario);

        notificadorCorreo.enviar(correo, "Tu cuenta de ChibchaWeb",
                "Hola, " + usuario.getNombreMostrado() + ".\n\n"
                + "Se creó tu cuenta de ChibchaWeb con el rol " + usuario.getRol().getNombre() + ".\n"
                + "Usuario: " + correo + "\n"
                + "Contraseña temporal: " + contrasenaTemporal + "\n\n"
                + "Si quieres cambiarla, usa \"¿Olvidaste tu contraseña?\" en la pantalla de inicio de sesión.");
        auditoriaService.registrarAccion(idAdministrador, "CREAR_USUARIO", "Usuario#" + usuario.getIdUsuario(),
                "Correo: " + correo + "; rol: " + usuario.getRol());
        return new UsuarioCreadoResponse(usuario.getIdUsuario(), correo, usuario.getRol());
    }

    // ------------------------------------------------------------------ GDU-03

    /** Cuentas no eliminadas, filtradas por correo o nombre y por rol. */
    @Transactional(readOnly = true)
    @Override
    public List<UsuarioResponse> listarUsuarios(String texto, RolUsuario rol) {
        String buscado = texto == null ? "" : texto.trim().toLowerCase();
        List<Usuario> usuarios = usuarioRepository.listarVisibles().stream()
                .filter(u -> rol == null || u.getRol() == rol)
                .filter(u -> buscado.isEmpty()
                        || u.getCorreo().contains(buscado)
                        || u.getNombreMostrado().toLowerCase().contains(buscado))
                .toList();
        return aRespuestas(usuarios);
    }

    @Transactional(readOnly = true)
    @Override
    public UsuarioResponse consultarUsuario(Long idUsuario) {
        Usuario usuario = buscarVisible(idUsuario);
        return aRespuesta(usuario, perfilService.perfilDeUsuario(idUsuario).orElse(null));
    }

    /** Cifras del panel principal del administrador. */
    @Transactional(readOnly = true)
    @Override
    public ResumenUsuariosResponse resumen() {
        List<Usuario> usuarios = usuarioRepository.listarVisibles();
        List<UsuarioResponse> respuestas = aRespuestas(usuarios);
        long clientes = contarRol(usuarios, RolUsuario.CLIENTE);
        long distribuidores = contarRol(usuarios, RolUsuario.DISTRIBUIDOR);
        long empleados = usuarios.stream()
                .filter(u -> u.getRol().esDeEmpleado() && u.getRol() != RolUsuario.ADMIN_SISTEMA)
                .count();
        long porCompletar = respuestas.stream()
                .filter(r -> r.perfil() != null && r.perfil().estado() == EstadoPerfil.PENDIENTE_COMPLETAR)
                .count();
        long suspendidas = usuarios.stream().filter(u -> u.getEstado() == EstadoUsuario.SUSPENDIDO).count();
        return new ResumenUsuariosResponse(usuarios.size(), clientes, distribuidores, empleados, porCompletar,
                suspendidas, respuestas.stream().limit(CUENTAS_RECIENTES).toList());
    }

    // ------------------------------------------------------------------ GDU-02

    @Transactional
    @Override
    public void modificarUsuario(Long idUsuario, ModificarUsuarioRequest solicitud, Long idAdministrador) {
        Usuario usuario = buscarVisible(idUsuario);
        String correo = Usuario.normalizarCorreo(solicitud.correo());

        usuarioRepository.buscarPorCorreo(correo)
                .filter(otro -> !otro.getIdUsuario().equals(idUsuario))
                .ifPresent(otro -> {
                    throw new ErrorNegocio("CORREO_EN_USO", "El correo " + correo
                            + " ya pertenece a otra cuenta de usuario. Los cambios no se guardaron.",
                            Map.of("correo", correo));
                });
        boolean esSuCuenta = idUsuario.equals(idAdministrador);
        if (esSuCuenta && (solicitud.rol() != usuario.getRol() || solicitud.estado() != usuario.getEstado())) {
            throw new ErrorNegocio("CAMBIO_PROPIA_CUENTA",
                    "No puedes cambiar el rol ni el estado de tu propia cuenta.");
        }
        if (solicitud.estado() == EstadoUsuario.ELIMINADO) {
            throw new ErrorNegocio("ESTADO_INVALIDO", "Para eliminar la cuenta usa la opción Eliminar.");
        }

        List<String> cambios = new ArrayList<>();
        if (!correo.equals(usuario.getCorreo())) {
            cambios.add("correo: " + usuario.getCorreo() + " → " + correo);
            usuario.cambiarCorreo(correo);
        }
        if (!solicitud.nombreMostrado().trim().equals(usuario.getNombreMostrado())) {
            cambios.add("nombre: " + usuario.getNombreMostrado() + " → " + solicitud.nombreMostrado().trim());
            usuario.cambiarNombreMostrado(solicitud.nombreMostrado());
        }
        if (solicitud.rol() != usuario.getRol()) {
            cambios.add("rol: " + usuario.getRol() + " → " + solicitud.rol());
            usuario.asignarRol(solicitud.rol());
        }
        if (solicitud.estado() != usuario.getEstado()) {
            cambios.add("estado: " + usuario.getEstado() + " → " + solicitud.estado());
            if (solicitud.estado() == EstadoUsuario.SUSPENDIDO) {
                usuario.suspender();
            } else {
                usuario.reactivar();
            }
        }
        if (!cambios.isEmpty()) {
            usuarioRepository.save(usuario);
            auditoriaService.registrarAccion(idAdministrador, "MODIFICAR_USUARIO", "Usuario#" + idUsuario,
                    String.join("; ", cambios));
        }
    }

    // ------------------------------------------------------------------ GDU-04

    /**
     * Borrado lógico (decisión 9): inhabilita el perfil, marca la cuenta como
     * ELIMINADO y deja de mostrarla. Sus sesiones dejan de servir porque el
     * filtro JWT solo acepta cuentas activas.
     */
    @Transactional
    @Override
    public UsuarioEliminadoResponse eliminarUsuario(Long idUsuario, Long idAdministrador) {
        if (idUsuario.equals(idAdministrador)) {
            throw new ErrorNegocio("CAMBIO_PROPIA_CUENTA", "No puedes eliminar tu propia cuenta.");
        }
        Usuario usuario = buscarVisible(idUsuario);
        int sesiones = usuario.sesionesAbiertas(generadorToken.horasVigencia());

        perfilService.perfilDeUsuario(idUsuario)
                .ifPresent(perfil -> perfilService.inhabilitarPerfil(perfil.idPerfil()));
        usuario.eliminar();
        usuarioRepository.save(usuario);
        RegistroAuditoria registro = auditoriaService.registrarAccion(idAdministrador, "ELIMINAR_USUARIO",
                "Usuario#" + idUsuario, "Correo: " + usuario.getCorreo());
        return new UsuarioEliminadoResponse(usuario.getCorreo(), sesiones, registro.getFechaHora());
    }

    // ------------------------------------------------------------------ decisión 6

    /**
     * Intento fallido de tarjeta en el perfil del cliente (decisión 6): usa
     * el mismo contador del inicio de sesión. Se guarda en su propia
     * transacción, porque la del perfil se deshace al rechazarse la tarjeta.
     * Si con este intento la cuenta queda bloqueada, lanza CUENTA_BLOQUEADA.
     *
     * @return los intentos que le quedan
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW, noRollbackFor = ErrorNegocio.class)
    @Override
    public int registrarIntentoFallido(Long idUsuario) {
        Usuario usuario = buscarVisible(idUsuario);
        LocalDateTime ahora = LocalDateTime.now();
        usuario.registrarIntentoFallido(ahora);
        usuarioRepository.save(usuario);
        if (usuario.estaBloqueadoTemporalmente(ahora)) {
            throw AutenticacionServiceImpl.cuentaBloqueada(usuario, ahora);
        }
        return usuario.intentosRestantes();
    }

    /** Rechaza la operación si la cuenta está bloqueada por intentos fallidos. */
    @Transactional(readOnly = true)
    @Override
    public void exigirSinBloqueo(Long idUsuario) {
        Usuario usuario = buscarVisible(idUsuario);
        LocalDateTime ahora = LocalDateTime.now();
        if (usuario.estaBloqueadoTemporalmente(ahora)) {
            throw AutenticacionServiceImpl.cuentaBloqueada(usuario, ahora);
        }
    }

    // ------------------------------------------------------------------ apoyo

    private Usuario buscarVisible(Long idUsuario) {
        return usuarioRepository.findById(idUsuario)
                .filter(u -> !u.estaEliminado())
                .orElseThrow(() -> new RecursoNoEncontrado("La cuenta de usuario no existe."));
    }

    private static long contarRol(List<Usuario> usuarios, RolUsuario rol) {
        return usuarios.stream().filter(u -> u.getRol() == rol).count();
    }

    private List<UsuarioResponse> aRespuestas(List<Usuario> usuarios) {
        Map<Long, PerfilAsociadoResponse> perfiles = perfilService.perfilesDeUsuarios(
                usuarios.stream().map(Usuario::getIdUsuario).toList());
        return usuarios.stream().map(u -> aRespuesta(u, perfiles.get(u.getIdUsuario()))).toList();
    }

    private UsuarioResponse aRespuesta(Usuario u, PerfilAsociadoResponse perfil) {
        return new UsuarioResponse(u.getIdUsuario(), u.getCorreo(), u.getNombreMostrado(), u.getRol(),
                u.getEstado(), u.getFechaCreacion(), u.getUltimoAcceso(), u.getFechaCambioContrasena(),
                u.sesionesAbiertas(generadorToken.horasVigencia()), perfil);
    }
}
