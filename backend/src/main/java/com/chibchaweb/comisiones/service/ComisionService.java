package com.chibchaweb.comisiones.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chibchaweb.comisiones.domain.Cheque;
import com.chibchaweb.comisiones.domain.Comision;
import com.chibchaweb.comisiones.domain.GeneradorFolio;
import com.chibchaweb.comisiones.dto.ChequeResponse;
import com.chibchaweb.comisiones.dto.ChequesGeneradosResponse;
import com.chibchaweb.comisiones.dto.ComisionResponse;
import com.chibchaweb.comisiones.dto.ComisionesPeriodoResponse;
import com.chibchaweb.comisiones.dto.ResumenComisionesResponse;
import com.chibchaweb.comisiones.repository.ChequeRepository;
import com.chibchaweb.comisiones.repository.ComisionRepository;
import com.chibchaweb.comun.excepcion.ErrorNegocio;
import com.chibchaweb.pagos.domain.PagoDominios;
import com.chibchaweb.pagos.service.PagoService;
import com.chibchaweb.perfiles.domain.CategoriaDistribuidor;
import com.chibchaweb.perfiles.domain.PerfilDistribuidor;
import com.chibchaweb.perfiles.domain.PerfilEmpleado;
import com.chibchaweb.perfiles.service.PerfilService;
import com.chibchaweb.seguridad.service.AuditoriaService;

/**
 * Módulo 7 — Comisiones a distribuidores (COM). Al cerrar un periodo
 * (un mes ya terminado) se calcula la comisión de cada distribuidor con
 * pagos de dominios aprobados en ese mes (COM-02) y se emite un cheque por
 * cada uno (COM-01). Una comisión ya pagada no se vuelve a pagar.
 */
@Service
public class ComisionService {

    private static final DateTimeFormatter NOMBRE_PERIODO =
            DateTimeFormatter.ofPattern("MMMM 'de' yyyy", Locale.forLanguageTag("es-CO"));

    private final ComisionRepository comisionRepository;
    private final ChequeRepository chequeRepository;
    private final PagoService pagoService;
    private final PerfilService perfilService;
    private final GeneradorFolio generadorFolio;
    private final AuditoriaService auditoriaService;

    public ComisionService(ComisionRepository comisionRepository, ChequeRepository chequeRepository,
                           PagoService pagoService, PerfilService perfilService, GeneradorFolio generadorFolio,
                           AuditoriaService auditoriaService) {
        this.comisionRepository = comisionRepository;
        this.chequeRepository = chequeRepository;
        this.pagoService = pagoService;
        this.perfilService = perfilService;
        this.generadorFolio = generadorFolio;
        this.auditoriaService = auditoriaService;
    }

    /** "Consultar comisiones": las pendientes del periodo (calculadas, sin guardar) y las ya pagadas. */
    @Transactional(readOnly = true)
    public ComisionesPeriodoResponse consultarComisiones(String periodo) {
        YearMonth mes = periodoCerrado(periodo);
        List<Comision> pendientes = calcularPendientes(mes);
        List<ComisionResponse> filas = new ArrayList<>(pendientes.stream().map(c -> fila(c, null)).toList());
        Map<Long, String> folios = chequeRepository.buscarDelPeriodo(mes.atDay(1), mes.atEndOfMonth()).stream()
                .collect(Collectors.toMap(ch -> ch.getComision().getIdComision(), Cheque::getFolio));
        comisionRepository.buscarDelPeriodo(mes.atDay(1), mes.atEndOfMonth()).stream()
                .sorted(Comparator.comparing(Comision::getMontoComision).reversed())
                .forEach(c -> filas.add(fila(c, folios.get(c.getIdComision()))));
        return new ComisionesPeriodoResponse(mes.toString(), nombre(mes), mes.atDay(1), mes.atEndOfMonth(), filas,
                pendientes.size(), total(pendientes));
    }

    /** Cifra del panel del empleado: comisiones pendientes del último mes cerrado. */
    @Transactional(readOnly = true)
    public ResumenComisionesResponse resumen() {
        YearMonth mes = YearMonth.now().minusMonths(1);
        List<Comision> pendientes = calcularPendientes(mes);
        return new ResumenComisionesResponse(mes.toString(), nombre(mes), pendientes.size(), total(pendientes));
    }

    /**
     * COM-01 Generar cheques de pago de comisiones, con COM-02. Si no hay
     * distribuidores con comisión pendiente responde "No hay comisiones pendientes".
     */
    @Transactional
    public ChequesGeneradosResponse generarChequesPeriodo(String periodo, Long idUsuario) {
        PerfilEmpleado empleado = perfilService.obtenerPerfilActivo(idUsuario, PerfilEmpleado.class);
        YearMonth mes = periodoCerrado(periodo);
        List<Comision> pendientes = calcularPendientes(mes);
        if (pendientes.isEmpty()) {
            throw new ErrorNegocio("SIN_COMISIONES", "No hay distribuidores con comisión pendiente para el periodo "
                    + nombre(mes) + ".", Map.of("nombrePeriodo", nombre(mes)));
        }
        List<ChequeResponse> cheques = new ArrayList<>();
        for (Comision comision : pendientes) {
            comisionRepository.save(comision);
            Cheque cheque = chequeRepository.save(Cheque.emitir(comision, empleado, generadorFolio));
            comisionRepository.save(comision);
            cheques.add(new ChequeResponse(cheque.getFolio(), cheque.getNombreBeneficiario(), cheque.getMonto(),
                    cheque.getFechaEmision()));
        }
        BigDecimal total = total(pendientes);
        auditoriaService.registrarAccion(idUsuario, "GENERAR_CHEQUES", "Periodo#" + mes,
                cheques.size() + " cheques · " + total + " COP");
        return new ChequesGeneradosResponse(mes.toString(), nombre(mes), cheques, total);
    }

    /** COM-02 para cada distribuidor con pagos aprobados en el mes y sin comisión registrada. */
    private List<Comision> calcularPendientes(YearMonth mes) {
        LocalDate inicio = mes.atDay(1);
        LocalDate fin = mes.atEndOfMonth();
        Set<Long> yaRegistrados = comisionRepository.buscarDelPeriodo(inicio, fin).stream()
                .map(c -> c.getDistribuidor().getIdPerfil()).collect(Collectors.toSet());
        Map<Long, List<PagoDominios>> porDistribuidor = new LinkedHashMap<>();
        Map<Long, PerfilDistribuidor> distribuidores = new LinkedHashMap<>();
        for (PagoDominios pago : pagoService.listarPagosAprobados(inicio, fin)) {
            Long id = pago.getDistribuidor().getIdPerfil();
            if (yaRegistrados.contains(id)) {
                continue;
            }
            distribuidores.putIfAbsent(id, pago.getDistribuidor());
            porDistribuidor.computeIfAbsent(id, k -> new ArrayList<>()).add(pago);
        }
        return porDistribuidor.entrySet().stream()
                .map(e -> Comision.calcular(distribuidores.get(e.getKey()), inicio, fin, e.getValue()))
                .filter(c -> c.getMontoComision().signum() > 0)
                .sorted(Comparator.comparing(Comision::getMontoComision).reversed())
                .toList();
    }

    /** "2026-10": solo meses que ya terminaron. */
    private static YearMonth periodoCerrado(String periodo) {
        YearMonth mes;
        try {
            mes = YearMonth.parse(periodo == null ? "" : periodo.trim());
        } catch (DateTimeParseException e) {
            throw new ErrorNegocio("FORMATO_INVALIDO", "Selecciona el periodo de cierre.",
                    Map.of("campos", Map.of("Periodo de cierre", "Obligatorio")));
        }
        if (!mes.isBefore(YearMonth.now())) {
            throw new ErrorNegocio("PERIODO_ABIERTO", "El periodo " + nombre(mes) + " aún no ha terminado.");
        }
        return mes;
    }

    private static String nombre(YearMonth mes) {
        return NOMBRE_PERIODO.format(mes);
    }

    private static BigDecimal total(List<Comision> comisiones) {
        return comisiones.stream().map(Comision::getMontoComision).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static ComisionResponse fila(Comision c, String folio) {
        int porcentaje = c.getPorcentaje().intValue();
        CategoriaDistribuidor categoria = Arrays.stream(CategoriaDistribuidor.values())
                .filter(cat -> cat.getPorcentajeComision() == porcentaje).findFirst()
                .orElse(c.getDistribuidor().getCategoria());
        return new ComisionResponse(c.getDistribuidor().getIdPerfil(), c.getDistribuidor().getTitular(), categoria,
                c.getMontoBase(), c.getPorcentaje(), c.getMontoComision(), c.getEstado(), folio);
    }
}
