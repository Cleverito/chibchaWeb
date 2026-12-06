package com.chibchaweb.hosting.dto;

import com.chibchaweb.hosting.domain.Plataforma;

public record SitioWebResponse(Long idSitio, String nombreDominio, Plataforma plataforma, String estado) {
}
