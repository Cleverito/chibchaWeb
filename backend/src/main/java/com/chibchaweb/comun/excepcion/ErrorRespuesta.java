package com.chibchaweb.comun.excepcion;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Cuerpo de todas las respuestas de error de la API. El frontend muestra
 * {@code mensaje} en el modal de error y, si viene, {@code errores} junto a cada campo.
 *
 * @param estado  código HTTP
 * @param mensaje texto para el usuario
 * @param errores errores por campo (nombre del campo → mensaje); vacío si no aplica
 * @param fecha   momento del error
 */
public record ErrorRespuesta(int estado, String mensaje, Map<String, String> errores, LocalDateTime fecha) {

    public static ErrorRespuesta de(int estado, String mensaje) {
        return new ErrorRespuesta(estado, mensaje, Map.of(), LocalDateTime.now());
    }

    public static ErrorRespuesta conCampos(int estado, String mensaje, Map<String, String> errores) {
        return new ErrorRespuesta(estado, mensaje, Map.copyOf(errores), LocalDateTime.now());
    }
}
