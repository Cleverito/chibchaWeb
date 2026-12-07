package com.chibchaweb.comisiones.service;

import com.chibchaweb.comisiones.dto.ChequesGeneradosResponse;
import com.chibchaweb.comisiones.dto.ComisionesPeriodoResponse;
import com.chibchaweb.comisiones.dto.ResumenComisionesResponse;

/**
 * Módulo 7 — Comisiones a distribuidores (COM). Al cerrar un periodo
 * (un mes ya terminado) se calcula la comisión de cada distribuidor con
 * pagos de dominios aprobados en ese mes (COM-02) y se emite un cheque por
 * cada uno (COM-01). Una comisión ya pagada no se vuelve a pagar.
 */
public interface ComisionService {

    /** "Consultar comisiones": las pendientes del periodo (calculadas, sin guardar) y las ya pagadas. */
    ComisionesPeriodoResponse consultarComisiones(String periodo);

    /** Cifra del panel del empleado: comisiones pendientes del último mes cerrado. */
    ResumenComisionesResponse resumen();

    /**
     * COM-01 Generar cheques de pago de comisiones, con COM-02. Si no hay
     * distribuidores con comisión pendiente responde "No hay comisiones pendientes".
     */
    ChequesGeneradosResponse generarChequesPeriodo(String periodo, Long idUsuario);
}
