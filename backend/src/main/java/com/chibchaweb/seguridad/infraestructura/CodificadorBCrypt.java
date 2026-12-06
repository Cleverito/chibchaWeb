package com.chibchaweb.seguridad.infraestructura;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import com.chibchaweb.seguridad.domain.CodificadorContrasena;

/** Adaptador de CodificadorContrasena con BCrypt (RNF-SEG-07). */
@Component
public class CodificadorBCrypt implements CodificadorContrasena {

    private final BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder();

    @Override
    public String codificar(String textoPlano) {
        return bcrypt.encode(textoPlano);
    }

    @Override
    public boolean coincide(String textoPlano, String hash) {
        return bcrypt.matches(textoPlano, hash);
    }
}
