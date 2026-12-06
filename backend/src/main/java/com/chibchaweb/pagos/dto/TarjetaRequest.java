package com.chibchaweb.pagos.dto;

import com.chibchaweb.pagos.domain.Franquicia;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Tarjeta de crédito ingresada en un formulario. fechaExpiracion en formato
 * MM/AA. El código de seguridad (cvv) solo se envía a la entidad financiera
 * para la verificación; nunca se guarda.
 */
public record TarjetaRequest(
        @NotBlank(message = "Ingresa el titular de la tarjeta.")
        @Size(max = 150)
        String titular,
        @NotBlank(message = "Ingresa el número de la tarjeta.")
        String numero,
        @NotNull(message = "Selecciona la franquicia.")
        Franquicia franquicia,
        @NotBlank(message = "Ingresa la fecha de vencimiento.")
        @Pattern(regexp = "(0[1-9]|1[0-2])/\\d{2}", message = "La fecha de vencimiento tiene el formato MM/AA.")
        String fechaExpiracion,
        @Pattern(regexp = "\\d{3,4}", message = "El código de seguridad tiene 3 o 4 dígitos.")
        String cvv) {
}
