package com.chibchaweb.hosting.domain;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.chibchaweb.comun.excepcion.ErrorNegocio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/** Plan de hosting (Plata, Oro o Platino) con una tarifa por periodicidad. */
@Entity
@Table(name = "plan_hosting")
public class PlanHosting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_plan")
    private Long idPlan;

    @Enumerated(EnumType.STRING)
    @Column(name = "nombre", nullable = false, length = 10, unique = true)
    private NombrePlan nombre;

    @Column(name = "descripcion", length = 500)
    private String descripcion;

    @OneToMany(mappedBy = "plan", fetch = FetchType.LAZY)
    private List<TarifaPlan> tarifas = new ArrayList<>();

    /** Para JPA. */
    protected PlanHosting() {
    }

    /** Precio del plan para una periodicidad. */
    public BigDecimal precio(Periodicidad periodicidad) {
        return tarifas.stream()
                .filter(t -> t.getPeriodicidad() == periodicidad)
                .map(TarifaPlan::getPrecio)
                .findFirst()
                .orElseThrow(() -> new ErrorNegocio("TARIFA_INEXISTENTE", "El plan " + nombre.getNombre()
                        + " no tiene tarifa " + periodicidad.getNombre().toLowerCase() + "."));
    }

    public Long getIdPlan() {
        return idPlan;
    }

    public NombrePlan getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public List<TarifaPlan> getTarifas() {
        return List.copyOf(tarifas);
    }
}
