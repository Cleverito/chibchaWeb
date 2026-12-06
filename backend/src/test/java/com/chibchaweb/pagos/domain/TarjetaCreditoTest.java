package com.chibchaweb.pagos.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.YearMonth;

import org.junit.jupiter.api.Test;

class TarjetaCreditoTest {

    @Test
    void validaLaCantidadDeDigitosPorFranquicia() {
        assertTrue(TarjetaCredito.esNumeroValido("4716330288125503", Franquicia.VISA));
        assertFalse(TarjetaCredito.esNumeroValido("471633028812550", Franquicia.VISA));
        assertTrue(TarjetaCredito.esNumeroValido("30569309025904", Franquicia.DINERS));
        assertEquals("4716330288125503", TarjetaCredito.limpiarNumero("4716 3302 8812-5503"));
    }

    @Test
    void cadaCifradorDevuelveElNumeroOriginal() {
        SelectorCifrador selector = new SelectorCifrador();
        for (String numero : new String[] { "4716330288125500", "4716330288125501", "4716330288125502",
                "4716330288125503" }) {
            TarjetaCredito tarjeta = new TarjetaCredito(1L, "TITULAR", Franquicia.VISA, YearMonth.of(2029, 11));
            tarjeta.registrarNumero(numero, selector);
            assertEquals(numero, tarjeta.numeroPlano(selector));
            assertEquals("•••• " + numero.substring(12), tarjeta.enmascarar());
        }
    }

    @Test
    void tarjetaVencida() {
        assertTrue(TarjetaCredito.estaVencida(YearMonth.of(2020, 1), YearMonth.of(2026, 12)));
        assertFalse(TarjetaCredito.estaVencida(YearMonth.of(2026, 12), YearMonth.of(2026, 12)));
    }
}
