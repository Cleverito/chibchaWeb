package com.chibchaweb.dominios.infraestructura;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.chibchaweb.dominios.domain.RegistradorDominios;

/**
 * Registrador de dominios externo simulado (DOM-06): recibe el XML y lo
 * escribe en la consola del backend. Siempre lo acepta.
 */
@Component
public class RegistradorDominiosSimulado implements RegistradorDominios {

    private static final Logger log = LoggerFactory.getLogger(RegistradorDominiosSimulado.class);

    @Override
    public void enviar(String xml) {
        log.info("REGISTRADOR DE DOMINIOS SIMULADO: solicitud recibida\n{}", xml);
    }
}
