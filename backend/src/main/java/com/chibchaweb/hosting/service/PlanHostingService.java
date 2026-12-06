package com.chibchaweb.hosting.service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chibchaweb.comun.excepcion.ErrorNegocio;
import com.chibchaweb.hosting.domain.NombrePlan;
import com.chibchaweb.hosting.domain.PlanHosting;
import com.chibchaweb.hosting.domain.TarifaPlan;
import com.chibchaweb.hosting.dto.PlanHostingResponse;
import com.chibchaweb.hosting.repository.PlanHostingRepository;

/** Planes de hosting y sus tarifas. */
@Service
public class PlanHostingService {

    private final PlanHostingRepository planHostingRepository;

    public PlanHostingService(PlanHostingRepository planHostingRepository) {
        this.planHostingRepository = planHostingRepository;
    }

    @Transactional(readOnly = true)
    public List<PlanHostingResponse> listarPlanes() {
        return planHostingRepository.findAll().stream()
                .sorted(Comparator.comparing(PlanHosting::getNombre))
                .map(PlanHostingService::aRespuesta)
                .toList();
    }

    /** El plan con sus tarifas; lo usa Perfiles para contratar el plan de un cliente. */
    @Transactional(readOnly = true)
    public PlanHosting obtenerPlan(NombrePlan nombre) {
        return planHostingRepository.buscarPorNombre(nombre)
                .orElseThrow(() -> new ErrorNegocio("PLAN_INEXISTENTE",
                        "El plan " + nombre.getNombre() + " no está registrado. Revisa los datos iniciales de la base."));
    }

    private static PlanHostingResponse aRespuesta(PlanHosting plan) {
        Map<com.chibchaweb.hosting.domain.Periodicidad, java.math.BigDecimal> precios = new TreeMap<>();
        for (TarifaPlan tarifa : plan.getTarifas()) {
            precios.put(tarifa.getPeriodicidad(), tarifa.getPrecio());
        }
        return new PlanHostingResponse(plan.getIdPlan(), plan.getNombre(), plan.getDescripcion(), precios);
    }
}
