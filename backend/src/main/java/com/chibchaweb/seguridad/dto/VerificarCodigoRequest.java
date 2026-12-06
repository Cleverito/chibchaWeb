package com.chibchaweb.seguridad.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** AUTH-03, paso 2. */
public record VerificarCodigoRequest(
        @NotBlank @Email String correo,
        @NotBlank(message = "Ingresa el código de verificación.")
        @Pattern(regexp = "\\d{6}", message = "El código tiene 6 dígitos.")
        String codigo) {
}
