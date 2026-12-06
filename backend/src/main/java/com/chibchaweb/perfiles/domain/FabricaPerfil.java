package com.chibchaweb.perfiles.domain;

import com.chibchaweb.seguridad.domain.Usuario;

/**
 * Simple Factory: crea el perfil vacío del tipo que corresponde al rol del
 * usuario (GDU-01). Es el único lugar que conoce la relación rol → tipo de perfil.
 */
public class FabricaPerfil {

    public Perfil crearVacio(Usuario usuario) {
        return switch (usuario.getRol()) {
            case CLIENTE -> new PerfilCliente(usuario);
            case DISTRIBUIDOR -> new PerfilDistribuidor(usuario);
            case EMPLEADO, GESTOR_PERFILES, SOPORTE_TECNICO, ADMIN_SISTEMA -> new PerfilEmpleado(usuario);
        };
    }
}
