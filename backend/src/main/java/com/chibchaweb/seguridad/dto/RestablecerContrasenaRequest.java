package com.chibchaweb.seguridad.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** AUTH-03, paso 3. Se vuelve a enviar el código para que el cambio no dependa de un paso anterior. */
public record RestablecerContrasenaRequest(
        @NotBlank @Email String correo,
        @NotBlank @Pattern(regexp = "\\d{6}") String codigo,
        @NotBlank(message = "Ingresa la nueva contraseña.") String nuevaContrasena) {
}
