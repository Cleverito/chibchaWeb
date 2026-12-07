package com.chibchaweb.seguridad.service;

import java.util.List;

import com.chibchaweb.seguridad.domain.RolUsuario;
import com.chibchaweb.seguridad.dto.ModificarUsuarioRequest;
import com.chibchaweb.seguridad.dto.RegistrarUsuarioRequest;
import com.chibchaweb.seguridad.dto.ResumenUsuariosResponse;
import com.chibchaweb.seguridad.dto.UsuarioCreadoResponse;
import com.chibchaweb.seguridad.dto.UsuarioEliminadoResponse;
import com.chibchaweb.seguridad.dto.UsuarioResponse;

/** Módulo 2 — Gestión de usuarios por el administrador (GDU-01 a GDU-04). */
public interface UsuarioService {

    /**
     * Crea la cuenta con una contraseña temporal, crea su perfil vacío y le
     * envía las credenciales por correo.
     */
    UsuarioCreadoResponse registrarUsuario(RegistrarUsuarioRequest solicitud, Long idAdministrador);

    /** Cuentas no eliminadas, filtradas por correo o nombre y por rol. */
    List<UsuarioResponse> listarUsuarios(String texto, RolUsuario rol);

    UsuarioResponse consultarUsuario(Long idUsuario);

    /** Cifras del panel principal del administrador. */
    ResumenUsuariosResponse resumen();

    void modificarUsuario(Long idUsuario, ModificarUsuarioRequest solicitud, Long idAdministrador);

    /**
     * Borrado lógico (decisión 9): inhabilita el perfil, marca la cuenta como
     * ELIMINADO y deja de mostrarla. Sus sesiones dejan de servir porque el
     * filtro JWT solo acepta cuentas activas.
     */
    UsuarioEliminadoResponse eliminarUsuario(Long idUsuario, Long idAdministrador);

    /**
     * Intento fallido de tarjeta en el perfil del cliente (decisión 6): usa
     * el mismo contador del inicio de sesión. Se guarda en su propia
     * transacción, porque la del perfil se deshace al rechazarse la tarjeta.
     * Si con este intento la cuenta queda bloqueada, lanza CUENTA_BLOQUEADA.
     *
     * @return los intentos que le quedan
     */
    int registrarIntentoFallido(Long idUsuario);

    /** Rechaza la operación si la cuenta está bloqueada por intentos fallidos. */
    void exigirSinBloqueo(Long idUsuario);
}
