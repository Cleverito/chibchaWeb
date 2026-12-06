package com.chibchaweb.comun.excepcion;

/**
 * "Fallo en la persistencia en la base de datos" de los diagramas de actividades.
 * Se lanza cuando no se pudo guardar una operación; el usuario ve un mensaje
 * genérico con la opción "Aceptar".
 */
public class ErrorPersistencia extends RuntimeException {

    public ErrorPersistencia(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
