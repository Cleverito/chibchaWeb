package com.chibchaweb.pagos.infraestructura;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.chibchaweb.pagos.domain.DatosTarjeta;
import com.chibchaweb.pagos.domain.ProcesadorPago;
import com.chibchaweb.pagos.domain.ResultadoAutorizacion;

/**
 * Entidad financiera simulada. Rechaza las tarjetas cuyo número termina en
 * 0000, para poder probar el caso "No pudimos validar tu tarjeta"; aprueba
 * todas las demás.
 */
@Component
public class ProcesadorPagoSimulado implements ProcesadorPago {

    private static final Logger log = LoggerFactory.getLogger(ProcesadorPagoSimulado.class);

    @Override
    public ResultadoAutorizacion verificarTarjeta(DatosTarjeta tarjeta) {
        String ultimos = tarjeta.numero().substring(tarjeta.numero().length() - 4);
        if (tarjeta.numero().endsWith("0000")) {
            log.info("ENTIDAD FINANCIERA SIMULADA: tarjeta •••• {} rechazada.", ultimos);
            return ResultadoAutorizacion.rechazada(
                    "La entidad financiera no reconoce los datos de la tarjeta terminada en " + ultimos + ".");
        }
        log.info("ENTIDAD FINANCIERA SIMULADA: tarjeta •••• {} verificada.", ultimos);
        return ResultadoAutorizacion.aprobada("VER-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
    }
}
