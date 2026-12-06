package com.chibchaweb.pagos.domain;

import java.time.YearMonth;

/** Datos que se envían a la entidad financiera para verificar una tarjeta, antes de cifrarla. */
public record DatosTarjeta(String titular, String numero, Franquicia franquicia, YearMonth fechaExpiracion) {
}
