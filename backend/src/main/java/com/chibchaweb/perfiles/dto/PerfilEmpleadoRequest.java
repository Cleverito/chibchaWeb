package com.chibchaweb.perfiles.dto;

import java.time.LocalDate;

import com.chibchaweb.perfiles.domain.NivelSoporte;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** GDP-01 y GDP-02. nivelSoporte null = "No aplica". fechaIngreso solo se usa al completar. */
public record PerfilEmpleadoRequest(
        @NotNull @Valid DatosPerfilRequest datos,
        @Size(max = 80) String cargo,
        NivelSoporte nivelSoporte,
        LocalDate fechaIngreso) {
}
