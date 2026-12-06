package com.chibchaweb.perfiles.dto;

import com.chibchaweb.hosting.domain.NombrePlan;
import com.chibchaweb.hosting.domain.Periodicidad;
import com.chibchaweb.hosting.dto.SitioWebRequest;
import com.chibchaweb.pagos.dto.TarjetaRequest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/**
 * GDC-01, GDC-02, GDP-09 y GDP-10. El gestor envía el plan y la periodicidad;
 * el cliente envía la tarjeta. Al modificar, tarjeta va vacía si no cambia.
 */
public record PerfilClienteRequest(
        @NotNull @Valid DatosPerfilRequest datos,
        @Valid SitioWebRequest sitioWeb,
        @Valid TarjetaRequest tarjeta,
        NombrePlan plan,
        Periodicidad periodicidad) {
}
