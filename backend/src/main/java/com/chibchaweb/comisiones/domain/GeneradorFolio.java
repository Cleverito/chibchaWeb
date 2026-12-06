package com.chibchaweb.comisiones.domain;

import java.time.LocalDate;

/**
 * Puerto que entrega el siguiente folio de cheque ("CHQ-2026-0141"). La
 * implementación usa la secuencia folio_cheque_seq de la base de datos para
 * que dos cierres a la vez no repitan un folio.
 */
public interface GeneradorFolio {

    String siguienteFolio(LocalDate fechaEmision);
}
