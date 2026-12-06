package com.chibchaweb.hosting.dto;

import com.chibchaweb.hosting.domain.Plataforma;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SitioWebRequest(
        @NotBlank(message = "Ingresa el nombre de dominio del sitio.")
        @Size(max = 253)
        String nombreDominio,
        @NotNull(message = "Selecciona la plataforma.")
        Plataforma plataforma) {
}
