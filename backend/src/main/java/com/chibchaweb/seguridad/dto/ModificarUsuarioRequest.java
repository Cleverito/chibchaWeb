package com.chibchaweb.seguridad.dto;

import com.chibchaweb.seguridad.domain.EstadoUsuario;
import com.chibchaweb.seguridad.domain.RolUsuario;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** GDU-02. El estado solo puede ser ACTIVO o SUSPENDIDO. */
public record ModificarUsuarioRequest(
        @NotBlank(message = "Ingresa el correo electrónico.")
        @Email(message = "Ingresa un correo electrónico válido.")
        @Size(max = 150)
        String correo,
        @NotBlank(message = "Ingresa el nombre para mostrar.")
        @Size(max = 100, message = "El nombre puede tener hasta 100 caracteres.")
        String nombreMostrado,
        @NotNull(message = "Selecciona el rol.")
        RolUsuario rol,
        @NotNull(message = "Selecciona el estado de la cuenta.")
        EstadoUsuario estado) {
}
