package com.chibchaweb.hosting.service;

import java.util.List;

import com.chibchaweb.hosting.domain.NombrePlan;
import com.chibchaweb.hosting.domain.PlanHosting;
import com.chibchaweb.hosting.dto.PlanHostingResponse;

/** Planes de hosting y sus tarifas. */
public interface PlanHostingService {

    List<PlanHostingResponse> listarPlanes();

    /** El plan con sus tarifas; lo usa Perfiles para contratar el plan de un cliente. */
    PlanHosting obtenerPlan(NombrePlan nombre);
}
