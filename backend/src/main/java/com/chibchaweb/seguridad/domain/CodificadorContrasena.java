package com.chibchaweb.seguridad.domain;

/**
 * Puerto (Adapter): calcula y compara hashes de contraseñas y códigos.
 * La implementación usa una librería de hash y vive en infraestructura.
 */
public interface CodificadorContrasena {

    String codificar(String textoPlano);

    boolean coincide(String textoPlano, String hash);
}
