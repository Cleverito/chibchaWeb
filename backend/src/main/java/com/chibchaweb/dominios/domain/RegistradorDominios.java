package com.chibchaweb.dominios.domain;

/**
 * Puerto del Adapter hacia el registrador de dominios externo (DOM-06).
 * En el MVP lo implementa un registrador simulado que escribe el XML en la consola.
 */
public interface RegistradorDominios {

    void enviar(String xml);
}
