package com.chibchaweb.dominios.dto;

import java.util.List;

/** DOM-01: de una a tres opciones; la posición en la lista es la prioridad. */
public record SolicitudRegistroRequest(List<String> opciones) {
}
