package com.chibchaweb.comisiones.infraestructura;

import java.time.LocalDate;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import com.chibchaweb.comisiones.domain.GeneradorFolio;

/** Folios "CHQ-2026-0141": año de emisión y el siguiente valor de folio_cheque_seq. */
@Component
public class GeneradorFolioSecuencia implements GeneradorFolio {

    private final JdbcTemplate jdbc;

    public GeneradorFolioSecuencia(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public String siguienteFolio(LocalDate fechaEmision) {
        Long numero = jdbc.queryForObject("SELECT nextval('folio_cheque_seq')", Long.class);
        return String.format("CHQ-%d-%04d", fechaEmision.getYear(), numero);
    }
}
