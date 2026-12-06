package com.chibchaweb.comun.excepcion;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Cuerpo de todas las respuestas de error de la API. El frontend muestra
 * {@code mensaje} en el modal de error y, si viene, {@code errores} junto a cada campo.
 *
 * @param estado  código HTTP
 * @param codigo  identificador del error para el frontend (por ejemplo, CORREO_EN_USO)
 * @param mensaje texto para el usuario
 * @param errores errores por campo (nombre del campo → mensaje); vacío si no aplica
 * @param datos   valores extra para el modal (por ejemplo, intentosRestantes)
 * @param fecha   momento del error
 */
public record ErrorRespuesta(int estado, String codigo, String mensaje, Map<String, String> errores,
                             Map<String, Object> datos, LocalDateTime fecha) {

    public static ErrorRespuesta de(int estado, String codigo, String mensaje) {
        return new ErrorRespuesta(estado, codigo, mensaje, Map.of(), Map.of(), LocalDateTime.now());
    }

    public static ErrorRespuesta deNegocio(int estado, ErrorNegocio error) {
        return new ErrorRespuesta(estado, error.getCodigo(), error.getMessage(), Map.of(),
                error.getDatos(), LocalDateTime.now());
    }

    public static ErrorRespuesta conCampos(int estado, String mensaje, Map<String, String> errores) {
        return new ErrorRespuesta(estado, "CAMPOS_INVALIDOS", mensaje, Map.copyOf(errores), Map.of(),
                LocalDateTime.now());
    }
}
