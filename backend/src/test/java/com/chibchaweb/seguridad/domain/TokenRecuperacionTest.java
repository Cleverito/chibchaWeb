package com.chibchaweb.seguridad.domain;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TokenRecuperacionTest {

    private static final CodificadorContrasena CODIFICADOR = new CodificadorContrasena() {
        @Override
        public String codificar(String textoPlano) {
            return "hash:" + textoPlano;
        }

        @Override
        public boolean coincide(String textoPlano, String hash) {
            return hash.equals("hash:" + textoPlano);
        }
    };

    private final Usuario usuario = new Usuario("a@a.com", "Ana", RolUsuario.CLIENTE, "x");

    @Test
    void elCodigoCoincideYEstaVigente() {
        TokenRecuperacion token = TokenRecuperacion.generar(usuario, "482913", CODIFICADOR, 15);
        assertTrue(token.estaVigente());
        assertTrue(token.coincide("482913", CODIFICADOR));
        assertFalse(token.coincide("000000", CODIFICADOR));
    }

    @Test
    void unTokenUsadoNoEstaVigente() {
        TokenRecuperacion token = TokenRecuperacion.generar(usuario, "482913", CODIFICADOR, 15);
        token.marcarUsado();
        assertFalse(token.estaVigente());
    }

    @Test
    void unTokenVencidoNoEstaVigente() {
        TokenRecuperacion token = TokenRecuperacion.generar(usuario, "482913", CODIFICADOR, -1);
        assertFalse(token.estaVigente());
    }
}
