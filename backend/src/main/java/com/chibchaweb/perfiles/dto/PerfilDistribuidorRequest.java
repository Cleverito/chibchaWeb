package com.chibchaweb.perfiles.dto;

import com.chibchaweb.pagos.dto.TarjetaRequest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * GDP-05 y GDP-06. La tarjeta se pide al completar el perfil; totalDominios
 * lo registra el gestor al modificar (decisión 19).
 */
public record PerfilDistribuidorRequest(
        @NotNull @Valid DatosPerfilRequest datos,
        @Size(max = 150) String razonSocial,
        @Size(max = 150) String representanteLegal,
        @Valid TarjetaRequest tarjeta,
        Integer totalDominios) {
}
