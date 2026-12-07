package com.chibchaweb.pagos.service;

import java.time.LocalDate;
import java.util.List;

import com.chibchaweb.pagos.domain.PagoDominios;
import com.chibchaweb.pagos.dto.MontoResponse;
import com.chibchaweb.pagos.dto.PagoResponse;
import com.chibchaweb.pagos.repository.PagoRepository;

/**
 * Módulo 5 — Pagos (PAG). El cliente paga su plan de hosting y el
 * distribuidor sus dominios tramitados, con la tarjeta asociada (decisión 16).
 *
 * <p>Decisión 18: el pago se guarda como PENDIENTE en una transacción propia
 * antes de llamar a la entidad financiera; el resultado y sus efectos se
 * guardan en otra. Si algo falla después de que el banco aprueba, queda el
 * registro del pago y el código de autorización en la consola.
 */
public interface PagoService {

    /** PAG-01 Consultar monto a pagar (cliente). */
    MontoResponse consultarMontoHosting(Long idUsuario);

    /** PAG-02 Realizar pago con la tarjeta asociada (cliente), con PAG-03 (validar la transacción). */
    PagoResponse pagarHosting(Long idUsuario);

    /** PAG-03 Consultar monto a pagar (distribuidor): dominios pendientes × tarifa vigente. */
    MontoResponse consultarMontoDominios(Long idUsuario);

    /** PAG-04 Realizar pago con la tarjeta asociada (distribuidor), con PAG-06 (validar la transacción). */
    PagoResponse pagarDominios(Long idUsuario);

    /**
     * Para Comisiones (COM-01): pagos de dominios aprobados en el periodo,
     * con su distribuidor. Comisiones no usa PagoRepository directamente.
     */
    List<PagoDominios> listarPagosAprobados(LocalDate periodoInicio, LocalDate periodoFin);
}
