package com.chibchaweb.pagos.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import com.chibchaweb.comun.excepcion.ErrorNegocio;
import com.chibchaweb.comun.excepcion.RecursoNoEncontrado;
import com.chibchaweb.pagos.domain.DatosTarjeta;
import com.chibchaweb.pagos.domain.EstadoPago;
import com.chibchaweb.pagos.domain.Pago;
import com.chibchaweb.pagos.domain.PagoDominios;
import com.chibchaweb.pagos.domain.PagoHosting;
import com.chibchaweb.pagos.domain.ProcesadorPago;
import com.chibchaweb.pagos.domain.ResultadoAutorizacion;
import com.chibchaweb.pagos.domain.TarifaDominio;
import com.chibchaweb.pagos.dto.MontoResponse;
import com.chibchaweb.pagos.dto.PagoResponse;
import com.chibchaweb.pagos.repository.PagoRepository;
import com.chibchaweb.pagos.repository.TarifaDominioRepository;
import com.chibchaweb.pagos.service.MedioPagoService.TarjetaCobro;
import com.chibchaweb.perfiles.domain.PerfilCliente;
import com.chibchaweb.perfiles.domain.PerfilDistribuidor;
import com.chibchaweb.perfiles.service.PerfilService;
import com.chibchaweb.seguridad.service.AuditoriaService;

/**
 * Módulo 5 — Pagos (PAG). El cliente paga su plan de hosting y el
 * distribuidor sus dominios tramitados, con la tarjeta asociada (decisión 16).
 *
 * <p>Decisión 18: el pago se guarda como PENDIENTE en una transacción propia
 * antes de llamar a la entidad financiera; el resultado y sus efectos se
 * guardan en otra. Si algo falla después de que el banco aprueba, queda el
 * registro del pago y el código de autorización en la consola.
 */
@Service
public class PagoService {

    /** El cliente puede pagar el periodo siguiente desde estos días antes del vencimiento. */
    static final int DIAS_ANTES_DEL_VENCIMIENTO = 30;
    /** Un pago PENDIENTE más reciente que esto indica que hay otro cobro en curso. */
    static final int MINUTOS_PAGO_EN_CURSO = 10;

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy",
            Locale.forLanguageTag("es-CO"));

    private final PagoRepository pagoRepository;
    private final TarifaDominioRepository tarifaDominioRepository;
    private final MedioPagoService medioPagoService;
    private final PerfilService perfilService;
    private final ProcesadorPago procesadorPago;
    private final AuditoriaService auditoriaService;
    private final TransactionTemplate transaccion;

    public PagoService(PagoRepository pagoRepository, TarifaDominioRepository tarifaDominioRepository,
                       MedioPagoService medioPagoService, PerfilService perfilService, ProcesadorPago procesadorPago,
                       AuditoriaService auditoriaService, TransactionTemplate transaccion) {
        this.pagoRepository = pagoRepository;
        this.tarifaDominioRepository = tarifaDominioRepository;
        this.medioPagoService = medioPagoService;
        this.perfilService = perfilService;
        this.procesadorPago = procesadorPago;
        this.auditoriaService = auditoriaService;
        this.transaccion = transaccion;
    }

    // ------------------------------------------------------------ Cliente

    /** PAG-01 Consultar monto a pagar (cliente). */
    @Transactional(readOnly = true)
    public MontoResponse consultarMontoHosting(Long idUsuario) {
        PerfilCliente cliente = perfilService.obtenerPerfilActivo(idUsuario, PerfilCliente.class);
        BigDecimal monto = cliente.calcularMontoAPagar();
        var tarjeta = medioPagoService.medioPagoActivo(cliente.getIdPerfil()).orElse(null);
        String motivo = motivoNoPagoHosting(cliente);
        if (motivo == null && tarjeta == null) {
            motivo = "No tienes una tarjeta de crédito asociada. Regístrala en Mi perfil.";
        }
        return new MontoResponse(monto, "COP", "Plan " + cliente.getPlan().getNombre().getNombre() + " · "
                + cliente.getPeriodicidad().getNombre().toLowerCase(Locale.ROOT), tarjeta, motivo == null, motivo,
                cliente.getPlan().getNombre(), cliente.getPeriodicidad(), cliente.getFechaProximoVencimiento(),
                cliente.getFechaProximoVencimiento(), cliente.finDelPeriodo(),
                null, null, null, null, null, null);
    }

    /** PAG-02 Realizar pago con la tarjeta asociada (cliente), con PAG-03 (validar la transacción). */
    public PagoResponse pagarHosting(Long idUsuario) {
        Preparado preparado = transaccion.execute(estado -> {
            PerfilCliente cliente = perfilService.obtenerPerfilActivo(idUsuario, PerfilCliente.class);
            String motivo = motivoNoPagoHosting(cliente);
            if (motivo != null) {
                throw new ErrorNegocio("PAGO_NO_DISPONIBLE", motivo);
            }
            TarjetaCobro cobro = medioPagoService.tarjetaParaCobro(cliente.getIdPerfil());
            exigirSinPagoEnCurso(cobro);
            Pago pago = pagoRepository.save(new PagoHosting(cliente, cobro.tarjeta()));
            return new Preparado(pago.getIdPago(), cobro.datos(), pago.getMonto());
        });
        return procesar(preparado, idUsuario);
    }

    private String motivoNoPagoHosting(PerfilCliente cliente) {
        LocalDate habilitado = cliente.getFechaProximoVencimiento().toLocalDate().minusDays(DIAS_ANTES_DEL_VENCIMIENTO);
        if (LocalDate.now().isBefore(habilitado)) {
            return "Tu plan está al día. Podrás pagar el siguiente periodo desde el " + FECHA.format(habilitado) + ".";
        }
        return null;
    }

    // -------------------------------------------------------- Distribuidor

    /** PAG-03 Consultar monto a pagar (distribuidor): dominios pendientes × tarifa vigente. */
    @Transactional(readOnly = true)
    public MontoResponse consultarMontoDominios(Long idUsuario) {
        PerfilDistribuidor distribuidor = perfilService.obtenerPerfilActivo(idUsuario, PerfilDistribuidor.class);
        TarifaDominio tarifa = tarifaVigente();
        int pendientes = distribuidor.getDominiosPendientesFacturar();
        var tarjeta = medioPagoService.medioPagoActivo(distribuidor.getIdPerfil()).orElse(null);
        String motivo = pendientes == 0 ? "No tienes dominios tramitados pendientes de facturar."
                : tarjeta == null ? "No tienes una tarjeta de crédito asociada. Comunícate con el gestor de perfiles."
                : null;
        return new MontoResponse(distribuidor.calcularMontoAPagar(tarifa.getCostoUnitario()), tarifa.getMoneda(),
                pendientes + " dominios tramitados", tarjeta, motivo == null, motivo,
                null, null, null, null, null,
                pendientes, tarifa.getCostoUnitario(), tarifa.getVigenteDesde(), distribuidor.getCategoria(),
                distribuidor.porcentajeComision(), distribuidor.getTotalDominios());
    }

    /** PAG-04 Realizar pago con la tarjeta asociada (distribuidor), con PAG-06 (validar la transacción). */
    public PagoResponse pagarDominios(Long idUsuario) {
        Preparado preparado = transaccion.execute(estado -> {
            PerfilDistribuidor distribuidor = perfilService.obtenerPerfilActivo(idUsuario, PerfilDistribuidor.class);
            if (distribuidor.getDominiosPendientesFacturar() == 0) {
                throw new ErrorNegocio("PAGO_NO_DISPONIBLE", "No tienes dominios tramitados pendientes de facturar.");
            }
            TarjetaCobro cobro = medioPagoService.tarjetaParaCobro(distribuidor.getIdPerfil());
            exigirSinPagoEnCurso(cobro);
            Pago pago = pagoRepository.save(
                    new PagoDominios(distribuidor, cobro.tarjeta(), tarifaVigente().getCostoUnitario()));
            return new Preparado(pago.getIdPago(), cobro.datos(), pago.getMonto());
        });
        return procesar(preparado, idUsuario);
    }

    private TarifaDominio tarifaVigente() {
        return tarifaDominioRepository.vigente()
                .orElseThrow(() -> new ErrorNegocio("SIN_TARIFA", "No hay una tarifa de dominios vigente."));
    }

    /**
     * Para Comisiones (COM-01): pagos de dominios aprobados en el periodo,
     * con su distribuidor. Comisiones no usa PagoRepository directamente.
     */
    @Transactional(readOnly = true)
    public List<PagoDominios> listarPagosAprobados(LocalDate periodoInicio, LocalDate periodoFin) {
        return pagoRepository.buscarPagosDominios(EstadoPago.APROBADO, periodoInicio.atStartOfDay(),
                periodoFin.plusDays(1).atStartOfDay());
    }

    // -------------------------------------------------------------- Común

    /**
     * Envía el cobro a la entidad financiera (fuera de cualquier transacción)
     * y luego registra el resultado y sus efectos.
     */
    private PagoResponse procesar(Preparado preparado, Long idUsuario) {
        Long idPago = preparado.idPago();
        ResultadoAutorizacion resultado = procesadorPago.autorizar(preparado.datos(), preparado.monto(), "COP");

        return transaccion.execute(estado -> {
            Pago pago = buscarPago(idPago);
            pago.registrarResultado(resultado);
            pagoRepository.save(pago);
            if (pago instanceof PagoHosting h) {
                perfilService.actualizarPerfil(h.getCliente());
            } else if (pago instanceof PagoDominios d) {
                perfilService.actualizarPerfil(d.getDistribuidor());
            }
            auditoriaService.registrarAccion(idUsuario,
                    pago.getEstado() == EstadoPago.APROBADO ? "PAGO_APROBADO" : "PAGO_FALLIDO", "Pago#" + idPago,
                    pago.getMonto() + " " + pago.getMoneda() + " · " + pago.tarjetaEnmascarada()
                            + (pago.getMotivoRechazo() == null ? " · " + pago.getCodigoAutorizacion()
                            : " · " + pago.getMotivoRechazo()));
            return aRespuesta(pago);
        });
    }

    private void exigirSinPagoEnCurso(TarjetaCobro cobro) {
        LocalDateTime desde = LocalDateTime.now().minusMinutes(MINUTOS_PAGO_EN_CURSO);
        if (pagoRepository.contarPorMedioYEstado(cobro.tarjeta().getIdMedioPago(), EstadoPago.PENDIENTE, desde) > 0) {
            throw new ErrorNegocio("PAGO_EN_CURSO", "Ya hay un pago en proceso con esta tarjeta. Espera unos minutos.");
        }
    }

    private Pago buscarPago(Long idPago) {
        return pagoRepository.findById(idPago).orElseThrow(() -> new RecursoNoEncontrado("El pago no existe."));
    }

    /** Pago PENDIENTE ya guardado, con los datos que se envían a la entidad financiera. */
    private record Preparado(Long idPago, DatosTarjeta datos, BigDecimal monto) {
    }

    private PagoResponse aRespuesta(Pago pago) {
        LocalDateTime vencimiento = null;
        Integer dominios = null;
        BigDecimal saldo = null;
        if (pago instanceof PagoHosting h) {
            vencimiento = h.getCliente().getFechaProximoVencimiento();
        } else if (pago instanceof PagoDominios d) {
            dominios = d.getCantidadDominios();
            saldo = d.getDistribuidor().calcularMontoAPagar(tarifaVigente().getCostoUnitario());
        }
        return new PagoResponse(pago.getIdPago(), pago.getEstado(), pago.getMonto(), pago.getMoneda(),
                pago.tarjetaEnmascarada(), pago.getFranquicia(), pago.getUltimosDigitos(), pago.getCodigoAutorizacion(),
                pago.getMotivoRechazo(), pago.getFecha(), vencimiento, dominios, saldo);
    }
}
