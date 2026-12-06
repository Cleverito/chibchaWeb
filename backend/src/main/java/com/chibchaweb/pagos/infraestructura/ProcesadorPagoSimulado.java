package com.chibchaweb.pagos.infraestructura;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.chibchaweb.pagos.domain.DatosTarjeta;
import com.chibchaweb.pagos.domain.ProcesadorPago;
import com.chibchaweb.pagos.domain.ResultadoAutorizacion;

/**
 * Entidad financiera simulada.
 * <ul>
 *   <li>Verificación (GDC-04): rechaza las tarjetas cuyo número termina en 0000.</li>
 *   <li>Cobro (PAG-02/04): rechaza con "Fondos insuficientes" las tarjetas que
 *       terminan en 9999 y con "Tarjeta vencida" las que ya vencieron;
 *       aprueba las demás.</li>
 * </ul>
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

    @Override
    public ResultadoAutorizacion autorizar(DatosTarjeta tarjeta, BigDecimal monto, String moneda) {
        String ultimos = tarjeta.numero().substring(tarjeta.numero().length() - 4);
        ResultadoAutorizacion resultado;
        if (tarjeta.fechaExpiracion().isBefore(YearMonth.now())) {
            resultado = ResultadoAutorizacion.rechazada("Tarjeta vencida");
        } else if (tarjeta.numero().endsWith("9999")) {
            resultado = ResultadoAutorizacion.rechazada("Fondos insuficientes");
        } else {
            String codigo = tarjeta.franquicia().name().charAt(0) + "-"
                    + ThreadLocalRandom.current().nextInt(100000, 1000000);
            resultado = ResultadoAutorizacion.aprobada(codigo);
        }
        log.info("ENTIDAD FINANCIERA SIMULADA: cobro de {} {} a la tarjeta •••• {}: {}.", monto, moneda, ultimos,
                resultado.aprobada() ? "aprobado " + resultado.codigo() : "rechazado (" + resultado.motivo() + ")");
        return resultado;
    }
}
