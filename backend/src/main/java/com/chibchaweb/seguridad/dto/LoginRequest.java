package com.chibchaweb.seguridad.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** AUTH-02. El usuario es el correo (decisión 4). */
public record LoginRequest(
        @NotBlank(message = "Ingresa tu correo electrónico.")
        @Email(message = "Ingresa un correo electrónico válido.")
        String correo,
        @NotBlank(message = "Ingresa tu contraseña.")
        String contrasena) {
}
