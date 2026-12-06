package com.chibchaweb.pagos.domain;

/** Respuesta de la entidad financiera: aprobada o no, con su código y el motivo del rechazo. */
public record ResultadoAutorizacion(boolean aprobada, String codigo, String motivo) {

    public static ResultadoAutorizacion aprobada(String codigo) {
        return new ResultadoAutorizacion(true, codigo, null);
    }

    public static ResultadoAutorizacion rechazada(String motivo) {
        return new ResultadoAutorizacion(false, null, motivo);
    }
}
