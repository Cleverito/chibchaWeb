package com.chibchaweb.perfiles.domain;

import java.time.LocalDate;
import java.util.Map;

import com.chibchaweb.seguridad.domain.Usuario;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

/**
 * Perfil de un distribuidor. En el MVP solo se lleva la cuenta de los dominios
 * que maneja (decisión 19); con ella se calcula su categoría y su comisión.
 */
@Entity
@Table(name = "perfil_distribuidor")
@DiscriminatorValue("DISTRIBUIDOR")
@PrimaryKeyJoinColumn(name = "id_perfil")
public class PerfilDistribuidor extends Perfil {

    @Column(name = "razon_social", length = 150)
    private String razonSocial;

    @Column(name = "representante_legal", length = 150)
    private String representanteLegal;

    @Enumerated(EnumType.STRING)
    @Column(name = "categoria", nullable = false, length = 10)
    private CategoriaDistribuidor categoria;

    /** Desde cuándo tiene la categoría actual ("Premium desde"). */
    @Column(name = "fecha_categoria")
    private LocalDate fechaCategoria;

    @Column(name = "total_dominios", nullable = false)
    private Integer totalDominios;

    @Column(name = "dominios_pendientes_facturar", nullable = false)
    private Integer dominiosPendientesFacturar;

    /** Para JPA. */
    protected PerfilDistribuidor() {
    }

    public PerfilDistribuidor(Usuario usuario) {
        super(usuario);
        this.categoria = CategoriaDistribuidor.BASICO;
        this.totalDominios = 0;
        this.dominiosPendientesFacturar = 0;
    }

    @Override
    public TipoPerfil tipo() {
        return TipoPerfil.DISTRIBUIDOR;
    }

    /** GDP-05. La categoría inicial es Básico. */
    public void completar(DatosPerfil datos, String razonSocial, String representanteLegal) {
        exigirPendiente();
        this.razonSocial = Direccion.limpiar(razonSocial);
        this.representanteLegal = Direccion.limpiar(representanteLegal);
        this.categoria = CategoriaDistribuidor.BASICO;
        this.fechaCategoria = LocalDate.now();
        completar(datos);
    }

    /**
     * GDP-06. El gestor también registra cuántos dominios maneja el
     * distribuidor (decisión 19); al guardar se recalcula la categoría.
     */
    public void modificar(DatosPerfil datos, String razonSocial, String representanteLegal, Integer totalDominios) {
        exigirModificable();
        this.razonSocial = Direccion.limpiar(razonSocial);
        this.representanteLegal = Direccion.limpiar(representanteLegal);
        modificar(datos);
        if (totalDominios != null) {
            registrarTotalDominios(totalDominios);
        }
    }

    /**
     * Los dominios nuevos quedan pendientes por facturar. Si el total baja,
     * los pendientes no pueden superar el total.
     */
    public void registrarTotalDominios(int nuevoTotal) {
        if (nuevoTotal < 0) {
            throw new com.chibchaweb.comun.excepcion.ErrorNegocio("FORMATO_INVALIDO", "Revisa los campos marcados.",
                    Map.of("campos", Map.of("Dominios tramitados", "No puede ser negativo")));
        }
        int diferencia = nuevoTotal - totalDominios;
        this.totalDominios = nuevoTotal;
        this.dominiosPendientesFacturar = Math.min(nuevoTotal, Math.max(0, dominiosPendientesFacturar + diferencia));
        actualizarCategoria();
    }

    /** Básico hasta 100 dominios, Premium desde 101. Devuelve true si la categoría cambió. */
    public boolean actualizarCategoria() {
        CategoriaDistribuidor nueva = CategoriaDistribuidor.para(totalDominios);
        if (nueva == categoria) {
            return false;
        }
        this.categoria = nueva;
        this.fechaCategoria = LocalDate.now();
        return true;
    }

    @Override
    protected void validarDatos(DatosPerfil datos, Map<String, String> campos) {
        if (datos.getTipoDocumento() != TipoDocumento.NIT) {
            campos.put("NIT", "Obligatorio");
        }
        if (razonSocial == null) {
            campos.put("Razón social", "Obligatorio");
        }
        if (representanteLegal == null) {
            campos.put("Representante legal", "Obligatorio");
        }
        if (datos.getDireccion().getCiudad() == null) {
            campos.put("Ciudad", "Obligatorio");
        }
    }

    /** PAG-03: costo acumulado de los dominios pendientes por facturar. */
    public java.math.BigDecimal calcularMontoAPagar(java.math.BigDecimal costoUnitario) {
        return costoUnitario.multiply(java.math.BigDecimal.valueOf(dominiosPendientesFacturar));
    }

    /** Efecto de un pago aprobado (PAG-04): los dominios cobrados quedan facturados. */
    public void marcarDominiosFacturados(int cantidad) {
        this.dominiosPendientesFacturar = Math.max(0, dominiosPendientesFacturar - cantidad);
    }

    public int porcentajeComision() {
        return categoria.getPorcentajeComision();
    }

    /** El titular de un distribuidor es su razón social. */
    @Override
    public String getTitular() {
        return razonSocial != null ? razonSocial : super.getTitular();
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public String getRepresentanteLegal() {
        return representanteLegal;
    }

    public CategoriaDistribuidor getCategoria() {
        return categoria;
    }

    public LocalDate getFechaCategoria() {
        return fechaCategoria;
    }

    public Integer getTotalDominios() {
        return totalDominios;
    }

    public Integer getDominiosPendientesFacturar() {
        return dominiosPendientesFacturar;
    }
}
