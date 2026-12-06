package com.chibchaweb.perfiles.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.chibchaweb.hosting.domain.NombrePlan;
import com.chibchaweb.hosting.domain.Periodicidad;
import com.chibchaweb.hosting.dto.SitioWebResponse;
import com.chibchaweb.pagos.dto.MedioPagoResponse;
import com.chibchaweb.perfiles.domain.CategoriaDistribuidor;
import com.chibchaweb.perfiles.domain.EstadoPerfil;
import com.chibchaweb.perfiles.domain.NivelSoporte;
import com.chibchaweb.perfiles.domain.TipoDocumento;
import com.chibchaweb.perfiles.domain.TipoPerfil;
import com.chibchaweb.seguridad.domain.EstadoUsuario;
import com.chibchaweb.seguridad.domain.RolUsuario;

/**
 * Detalle de un perfil (GDP-03, GDP-07, GDP-11, CONS-04 y GDC-03). Según el
 * tipo, solo una de las partes empleado, distribuidor o cliente viene llena.
 */
public record PerfilDetalleResponse(Long idPerfil, TipoPerfil tipo, EstadoPerfil estado, String titular,
                                    Cuenta cuenta, Datos datos, Empleado empleado, Distribuidor distribuidor,
                                    Cliente cliente, List<Modificacion> historial) {

    public record Cuenta(Long idUsuario, String correo, String nombreMostrado, RolUsuario rol,
                         EstadoUsuario estado, LocalDateTime fechaCreacion) {
    }

    public record Datos(String nombres, String apellidos, TipoDocumento tipoDocumento, String numeroDocumento,
                        String correoContacto, String telefono, String pais, String departamento, String ciudad,
                        String codigoPostal, String direccion) {
    }

    public record Empleado(String cargo, NivelSoporte nivelSoporte, LocalDate fechaIngreso) {
    }

    public record Distribuidor(String razonSocial, String representanteLegal, CategoriaDistribuidor categoria,
                               int porcentajeComision, int totalDominios, int dominiosPendientesFacturar,
                               LocalDate fechaCategoria, MedioPagoResponse tarjeta) {
    }

    public record Cliente(NombrePlan plan, Periodicidad periodicidad, BigDecimal precio,
                          LocalDateTime fechaProximoVencimiento, MedioPagoResponse tarjeta,
                          List<SitioWebResponse> sitios) {
    }

    /** Una línea del historial: "12 oct 2026 · Teléfono actualizado · L. Méndez". */
    public record Modificacion(LocalDateTime fecha, String descripcion, String autor) {
    }
}
