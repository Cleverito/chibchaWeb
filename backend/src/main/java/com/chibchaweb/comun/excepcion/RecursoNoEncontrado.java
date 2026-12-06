package com.chibchaweb.comun.excepcion;

/**
 * El recurso pedido no existe (por ejemplo, un perfil o un ticket con un id inexistente).
 */
public class RecursoNoEncontrado extends RuntimeException {

    public RecursoNoEncontrado(String mensaje) {
        super(mensaje);
    }
}
