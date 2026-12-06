package com.chibchaweb.dominios.domain;

import com.chibchaweb.perfiles.domain.Perfil;

/** Nombre y correo del solicitante, como van en el XML y en el detalle. */
public record Titular(String nombre, String correo) {

    public static Titular de(Perfil perfil) {
        String correo = perfil.getDatosPerfil() != null && perfil.getDatosPerfil().getCorreoContacto() != null
                ? perfil.getDatosPerfil().getCorreoContacto()
                : perfil.getUsuario().getCorreo();
        String nombre = perfil.getTitular() != null ? perfil.getTitular() : perfil.getUsuario().getNombreMostrado();
        return new Titular(nombre, correo);
    }
}
