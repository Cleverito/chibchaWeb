package com.chibchaweb.soporte.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.chibchaweb.comun.excepcion.ErrorNegocio;
import com.chibchaweb.hosting.domain.SitioWeb;
import com.chibchaweb.perfiles.domain.NivelSoporte;
import com.chibchaweb.perfiles.domain.PerfilCliente;
import com.chibchaweb.perfiles.domain.PerfilEmpleado;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

/**
 * Novedad que reporta un cliente sobre su sitio web (TICK-01). Empieza en el
 * Nivel 1; el técnico del nivel actual lo atiende y lo resuelve o lo escala
 * al siguiente nivel (TICK-05). En el último nivel no se puede escalar (decisión 23).
 */
@Entity
@Table(name = "ticket")
public class Ticket {

    static final int MAX_ASUNTO = 150;
    static final int MAX_DESCRIPCION = 2000;
    static final int MAX_COMENTARIO = 2000;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ticket")
    private Long idTicket;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_perfil_cliente", nullable = false)
    private PerfilCliente cliente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_sitio")
    private SitioWeb sitio;

    @Column(name = "asunto", nullable = false, length = MAX_ASUNTO)
    private String asunto;

    @Column(name = "descripcion", nullable = false, columnDefinition = "TEXT")
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 12)
    private EstadoTicket estado;

    @Enumerated(EnumType.STRING)
    @Column(name = "nivel_actual", nullable = false, length = 10)
    private NivelSoporte nivelActual;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_cierre")
    private LocalDateTime fechaCierre;

    @OneToMany(mappedBy = "ticket", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("fechaHora")
    private List<SeguimientoTicket> seguimientos = new ArrayList<>();

    /** Para JPA. */
    protected Ticket() {
    }

    /** TICK-01: el ticket queda PENDIENTE en el Nivel 1. */
    public Ticket(PerfilCliente cliente, SitioWeb sitio, String asunto, String descripcion) {
        this.cliente = Objects.requireNonNull(cliente);
        String a = asunto == null ? "" : asunto.trim();
        String d = descripcion == null ? "" : descripcion.trim();
        Map<String, String> campos = new LinkedHashMap<>();
        if (sitio == null) {
            campos.put("Sitio web afectado", "Obligatorio");
        } else if (!sitio.getIdPerfilCliente().equals(cliente.getIdPerfil())) {
            campos.put("Sitio web afectado", "No es uno de tus sitios");
        }
        if (a.isEmpty()) {
            campos.put("Asunto", "Obligatorio");
        } else if (a.length() > MAX_ASUNTO) {
            campos.put("Asunto", "Máximo " + MAX_ASUNTO + " caracteres");
        }
        if (d.isEmpty()) {
            campos.put("Descripción", "Obligatorio");
        } else if (d.length() > MAX_DESCRIPCION) {
            campos.put("Descripción", "Máximo " + MAX_DESCRIPCION + " caracteres");
        }
        if (!campos.isEmpty()) {
            throw new ErrorNegocio("FORMATO_INVALIDO", "Revisa los campos marcados antes de registrar el ticket.",
                    Map.of("campos", campos));
        }
        this.sitio = sitio;
        this.asunto = a;
        this.descripcion = d;
        this.estado = EstadoTicket.PENDIENTE;
        this.nivelActual = NivelSoporte.NIVEL1;
        this.fechaCreacion = LocalDateTime.now();
    }

    /** "Mostrar interfaz de atención": el ticket queda EN_ATENCION en el nivel del técnico. */
    public void atender(PerfilEmpleado empleado) {
        exigirAtendiblePor(empleado);
        if (estado == EstadoTicket.EN_ATENCION) {
            return;
        }
        estado = EstadoTicket.EN_ATENCION;
        registrarSeguimiento(empleado, TipoAccion.ATENCION, nivelActual,
                "Un técnico de " + nivelActual.getNombre() + " está revisando tu ticket.");
    }

    /** TICK-05 "documentar solución": el ticket queda RESUELTO en el nivel actual. */
    public void resolver(PerfilEmpleado empleado, String solucion) {
        exigirAtendiblePor(empleado);
        String texto = comentario(solucion, "Solución para el cliente");
        estado = EstadoTicket.RESUELTO;
        fechaCierre = LocalDateTime.now();
        registrarSeguimiento(empleado, TipoAccion.RESOLUCION, nivelActual, texto);
    }

    /** TICK-06 Escalar al siguiente nivel; en el último nivel lanza un error (decisión 23). */
    public void escalar(PerfilEmpleado empleado, String diagnostico) {
        exigirAtendiblePor(empleado);
        NivelSoporte siguiente = nivelActual.siguiente().orElseThrow(() -> new ErrorNegocio("ULTIMO_NIVEL",
                "El ticket está en el " + nivelActual.getNombre()
                        + ", el último nivel de servicio: no se puede escalar. Resuélvelo en este nivel."));
        String texto = comentario(diagnostico, "Diagnóstico y motivo del escalamiento");
        NivelSoporte origen = nivelActual;
        nivelActual = siguiente;
        estado = EstadoTicket.ESCALADO;
        registrarSeguimiento(empleado, TipoAccion.ESCALAMIENTO, origen, texto);
    }

    private void registrarSeguimiento(PerfilEmpleado empleado, TipoAccion tipo, NivelSoporte nivel, String texto) {
        seguimientos.add(new SeguimientoTicket(this, empleado, tipo, nivel, texto));
    }

    /** Solo el técnico del nivel actual atiende el ticket, y solo si no está resuelto. */
    public void exigirAtendiblePor(PerfilEmpleado empleado) {
        if (estado == EstadoTicket.RESUELTO) {
            throw new ErrorNegocio("TICKET_RESUELTO", "El ticket " + numero() + " ya está resuelto.");
        }
        if (!puedeAtender(empleado)) {
            throw new ErrorNegocio("NIVEL_NO_ASIGNADO", "Este ticket está asignado al " + nivelActual.getNombre()
                    + ". Solo el equipo de soporte de ese nivel puede atenderlo o escalarlo.");
        }
    }

    public boolean puedeAtender(PerfilEmpleado empleado) {
        return estado != EstadoTicket.RESUELTO && empleado.getNivelSoporte() == nivelActual;
    }

    private static String comentario(String texto, String campo) {
        String t = texto == null ? "" : texto.trim();
        if (t.isEmpty() || t.length() > MAX_COMENTARIO) {
            throw new ErrorNegocio("FORMATO_INVALIDO", "Escribe el diagnóstico antes de guardar.",
                    Map.of("campos", Map.of(campo, t.isEmpty() ? "Obligatorio" : "Máximo " + MAX_COMENTARIO + " caracteres")));
        }
        return t;
    }

    /** "TK-0318" (las pantallas lo muestran con #). */
    public String numero() {
        return idTicket == null ? "TK-" : String.format("TK-%04d", idTicket);
    }

    public Long getIdTicket() {
        return idTicket;
    }

    public PerfilCliente getCliente() {
        return cliente;
    }

    public SitioWeb getSitio() {
        return sitio;
    }

    public String getAsunto() {
        return asunto;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public EstadoTicket getEstado() {
        return estado;
    }

    public NivelSoporte getNivelActual() {
        return nivelActual;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public LocalDateTime getFechaCierre() {
        return fechaCierre;
    }

    public List<SeguimientoTicket> getSeguimientos() {
        return Collections.unmodifiableList(seguimientos);
    }
}
