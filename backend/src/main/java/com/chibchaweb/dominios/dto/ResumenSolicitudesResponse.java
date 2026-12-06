package com.chibchaweb.dominios.dto;

/** Cifras del panel del empleado (figura 33) y de las pestañas de DOM-03. */
public record ResumenSolicitudesResponse(long pendientes, long pendientesRegistro, long pendientesTransferencia,
                                         long enviadasMes) {
}
