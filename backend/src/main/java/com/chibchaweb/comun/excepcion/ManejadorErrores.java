package com.chibchaweb.comun.excepcion;

import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Convierte las excepciones de todos los módulos en una {@link ErrorRespuesta}
 * con el código HTTP que corresponde. Así ningún controlador tiene que
 * atrapar excepciones por su cuenta.
 */
@RestControllerAdvice
public class ManejadorErrores {

    private static final Logger log = LoggerFactory.getLogger(ManejadorErrores.class);

    /** Regla de negocio incumplida: el mensaje es para el usuario. */
    @ExceptionHandler(ErrorNegocio.class)
    public ResponseEntity<ErrorRespuesta> negocio(ErrorNegocio e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorRespuesta.deNegocio(HttpStatus.BAD_REQUEST.value(), e));
    }

    @ExceptionHandler(RecursoNoEncontrado.class)
    public ResponseEntity<ErrorRespuesta> noEncontrado(RecursoNoEncontrado e) {
        return responder(HttpStatus.NOT_FOUND, "NO_ENCONTRADO", e.getMessage());
    }

    /** Campos inválidos según las anotaciones de los DTO (@NotBlank, @Email, etc.). */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorRespuesta> validacion(MethodArgumentNotValidException e) {
        Map<String, String> errores = new LinkedHashMap<>();
        for (FieldError campo : e.getBindingResult().getFieldErrors()) {
            errores.putIfAbsent(campo.getField(), campo.getDefaultMessage());
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorRespuesta.conCampos(HttpStatus.BAD_REQUEST.value(),
                        "Revisa los campos marcados.", errores));
    }

    /** El cuerpo de la petición no es un JSON válido o tiene un valor con formato incorrecto. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorRespuesta> cuerpoInvalido(HttpMessageNotReadableException e) {
        return responder(HttpStatus.BAD_REQUEST, "CUERPO_INVALIDO", "La información enviada no es válida.");
    }

    /** Ruta de la API que no existe. */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorRespuesta> rutaInexistente(NoResourceFoundException e) {
        return responder(HttpStatus.NOT_FOUND, "NO_ENCONTRADO", "El recurso solicitado no existe.");
    }

    @ExceptionHandler(ErrorPersistencia.class)
    public ResponseEntity<ErrorRespuesta> persistencia(ErrorPersistencia e) {
        log.error("Fallo de persistencia", e);
        return responder(HttpStatus.SERVICE_UNAVAILABLE, "ERROR_PERSISTENCIA",
                "No se pudo guardar la información. Intenta de nuevo en unos minutos.");
    }

    /** Cualquier otro error: no se muestran detalles internos al usuario. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorRespuesta> inesperado(Exception e) {
        log.error("Error inesperado", e);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "ERROR_INESPERADO", "Ocurrió un error inesperado.");
    }

    private ResponseEntity<ErrorRespuesta> responder(HttpStatus estado, String codigo, String mensaje) {
        return ResponseEntity.status(estado).body(ErrorRespuesta.de(estado.value(), codigo, mensaje));
    }
}
