package com.chibchaweb.dominios.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.chibchaweb.comun.excepcion.ErrorNegocio;
import com.chibchaweb.perfiles.domain.Perfil;

import jakarta.persistence.CascadeType;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;

/** DOM-01: registro de un dominio nuevo, con hasta tres opciones en orden de prioridad. */
@Entity
@DiscriminatorValue("REGISTRO")
public class SolicitudRegistro extends SolicitudDominio {

    public static final int MAX_OPCIONES = 3;

    @OneToMany(mappedBy = "solicitud", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("prioridad")
    private List<OpcionDominio> opciones = new ArrayList<>();

    /** Para JPA. */
    protected SolicitudRegistro() {
    }

    public SolicitudRegistro(Perfil solicitante) {
        super(solicitante);
    }

    @Override
    public TipoTramite tipo() {
        return TipoTramite.REGISTRO;
    }

    /** Agrega la opción con la prioridad dada; rechaza repetidas y más de tres (nota de DOM-01). */
    public void agregarOpcion(String nombreDominio, int prioridad) {
        exigirPendiente();
        String nombre = normalizar(nombreDominio);
        String campo = "Opción " + prioridad;
        if (opciones.size() >= MAX_OPCIONES || prioridad < 1 || prioridad > MAX_OPCIONES) {
            throw new ErrorNegocio("DEMASIADAS_OPCIONES", "Puedes proponer máximo " + MAX_OPCIONES + " opciones.");
        }
        if (!esNombreDominioValido(nombre)) {
            throw formato(campo, "Formato nombre.com");
        }
        if (opciones.stream().anyMatch(o -> o.getNombreDominio().equals(nombre))) {
            throw formato(campo, "Repetida");
        }
        if (opciones.stream().anyMatch(o -> o.getPrioridad() == prioridad)) {
            throw formato(campo, "Prioridad repetida");
        }
        opciones.add(new OpcionDominio(this, nombre, prioridad));
        opciones.sort((a, b) -> Integer.compare(a.getPrioridad(), b.getPrioridad()));
    }

    private static ErrorNegocio formato(String campo, String regla) {
        return new ErrorNegocio("FORMATO_INVALIDO", "Revisa las opciones de dominio.",
                Map.of("campos", Map.of(campo, regla)));
    }

    /**
     * DOM-05: el empleado verifica las opciones en orden. Solo se puede
     * verificar la siguiente por revisar; la primera disponible queda
     * seleccionada y las demás ya no se revisan.
     */
    public void verificarOpcion(Long idOpcion, boolean disponible) {
        exigirPendiente();
        if (opcionSeleccionada().isPresent()) {
            throw new ErrorNegocio("OPCION_YA_SELECCIONADA", "Ya hay una opción disponible seleccionada.");
        }
        OpcionDominio siguiente = siguienteOpcionPorRevisar()
                .orElseThrow(() -> new ErrorNegocio("SIN_OPCIONES", "No quedan opciones por verificar."));
        if (!siguiente.getIdOpcion().equals(idOpcion)) {
            throw new ErrorNegocio("ORDEN_DE_PRIORIDAD",
                    "Verifica primero la opción " + siguiente.getPrioridad() + ", " + siguiente.getNombreDominio() + ".");
        }
        if (disponible) {
            siguiente.marcarDisponible();
        } else {
            siguiente.descartar();
        }
    }

    public Optional<OpcionDominio> siguienteOpcionPorRevisar() {
        if (opcionSeleccionada().isPresent()) {
            return Optional.empty();
        }
        return opciones.stream().filter(OpcionDominio::estaPorVerificar).findFirst();
    }

    public Optional<OpcionDominio> opcionSeleccionada() {
        return opciones.stream().filter(OpcionDominio::isSeleccionada).findFirst();
    }

    /** Todas las opciones se verificaron y ninguna está disponible. */
    public boolean opcionesAgotadas() {
        return opcionSeleccionada().isEmpty() && siguienteOpcionPorRevisar().isEmpty();
    }

    @Override
    public String dominioATramitar() {
        return opcionSeleccionada().map(OpcionDominio::getNombreDominio)
                .orElse(opciones.isEmpty() ? null : opciones.get(0).getNombreDominio());
    }

    @Override
    protected void exigirEnviable() {
        if (opcionSeleccionada().isEmpty()) {
            throw new ErrorNegocio("SIN_OPCION_DISPONIBLE",
                    opcionesAgotadas() ? "Ninguna opción está disponible: rechaza la solicitud."
                            : "Verifica las opciones hasta encontrar una disponible antes de aceptar la solicitud.");
        }
    }

    public List<OpcionDominio> getOpciones() {
        return Collections.unmodifiableList(opciones);
    }
}
