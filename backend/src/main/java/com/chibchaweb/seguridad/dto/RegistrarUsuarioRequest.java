package com.chibchaweb.seguridad.dto;

import com.chibchaweb.seguridad.domain.RolUsuario;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** GDU-01. El tipo de perfil sale del rol. */
public record RegistrarUsuarioRequest(
        @NotBlank(message = "Ingresa el correo electrónico.")
        @Email(message = "Ingresa un correo electrónico válido.")
        @Size(max = 150)
        String correo,
        @NotBlank(message = "Ingresa el nombre para mostrar.")
        @Size(max = 100, message = "El nombre puede tener hasta 100 caracteres.")
        String nombreMostrado,
        @NotNull(message = "Selecciona el rol.")
        RolUsuario rol) {
}
