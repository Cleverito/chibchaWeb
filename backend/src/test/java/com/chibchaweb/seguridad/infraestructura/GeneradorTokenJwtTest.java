package com.chibchaweb.seguridad.infraestructura;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Field;

import org.junit.jupiter.api.Test;

import com.chibchaweb.seguridad.domain.GeneradorToken;
import com.chibchaweb.seguridad.domain.RolUsuario;
import com.chibchaweb.seguridad.domain.Usuario;

class GeneradorTokenJwtTest {

    private static final String SECRETO = "clave-de-prueba-de-al-menos-32-caracteres";

    private static Usuario usuarioConId(long id) throws Exception {
        Usuario usuario = new Usuario("a@a.com", "Ana", RolUsuario.CLIENTE, "hash");
        Field campo = Usuario.class.getDeclaredField("idUsuario");
        campo.setAccessible(true);
        campo.set(usuario, id);
        return usuario;
    }

    @Test
    void elTokenGeneradoSeValidaYDevuelveElIdUsuario() throws Exception {
        GeneradorTokenJwt jwt = new GeneradorTokenJwt(SECRETO, 8);
        String token = jwt.generar(usuarioConId(42));
        assertEquals(3, token.split("\\.").length);
        assertEquals(Long.valueOf(42), jwt.validar(token));
    }

    @Test
    void unTokenAlteradoSeRechaza() throws Exception {
        GeneradorTokenJwt jwt = new GeneradorTokenJwt(SECRETO, 8);
        String[] partes = jwt.generar(usuarioConId(42)).split("\\.");
        String cuerpoFalso = java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(
                "{\"sub\":\"1\",\"rol\":\"ADMIN_SISTEMA\",\"iat\":0,\"exp\":9999999999}".getBytes());
        assertThrows(GeneradorToken.TokenInvalido.class,
                () -> jwt.validar(partes[0] + "." + cuerpoFalso + "." + partes[2]));
    }

    @Test
    void unTokenDeOtraClaveSeRechaza() throws Exception {
        String token = new GeneradorTokenJwt(SECRETO, 8).generar(usuarioConId(42));
        GeneradorTokenJwt otro = new GeneradorTokenJwt("otra-clave-distinta-de-al-menos-32-caracteres", 8);
        assertThrows(GeneradorToken.TokenInvalido.class, () -> otro.validar(token));
    }

    @Test
    void unTokenVencidoSeRechaza() throws Exception {
        GeneradorTokenJwt jwt = new GeneradorTokenJwt(SECRETO, 0);
        String token = jwt.generar(usuarioConId(42));
        assertThrows(GeneradorToken.TokenInvalido.class, () -> jwt.validar(token));
    }

    @Test
    void basuraSeRechaza() {
        GeneradorTokenJwt jwt = new GeneradorTokenJwt(SECRETO, 8);
        assertThrows(GeneradorToken.TokenInvalido.class, () -> jwt.validar("no-es-un-token"));
        assertThrows(GeneradorToken.TokenInvalido.class, () -> jwt.validar(null));
    }

    @Test
    void unSecretoCortoNoSeAcepta() {
        assertThrows(IllegalStateException.class, () -> new GeneradorTokenJwt("corto", 8));
    }
}
