package com.chibchaweb.perfiles.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.chibchaweb.comun.excepcion.ErrorNegocio;
import com.chibchaweb.seguridad.domain.RolUsuario;
import com.chibchaweb.seguridad.domain.Usuario;

class PerfilTest {

    private static Usuario usuario(RolUsuario rol) {
        return new Usuario("cuenta@chibchaweb.co", "Sofía Castro", rol, "hash");
    }

    private static DatosPerfil datosPersona(String documento, String telefono) {
        return new DatosPerfil("Sofía", "Castro León", TipoDocumento.CC, documento, telefono,
                "sofia.castro@correo.com", new Direccion("Colombia", null, "Bogotá", null, "Carrera 7 # 45-12"));
    }

    @SuppressWarnings("unchecked")
    private static Map<String, String> campos(ErrorNegocio error) {
        return (Map<String, String>) error.getDatos().get("campos");
    }

    @Test
    void completarEmpleadoLoDejaActivoYNormalizaElTelefono() {
        PerfilEmpleado perfil = new PerfilEmpleado(usuario(RolUsuario.EMPLEADO));
        perfil.completar(datosPersona("1019884345", "3204187766"), "Técnico de soporte", NivelSoporte.NIVEL1,
                LocalDate.of(2026, 11, 3));
        assertTrue(perfil.estaActivo());
        assertEquals("+57 320 418 7766", perfil.getDatosPerfil().getTelefono());
        assertEquals("Sofía Castro León", perfil.getTitular());
    }

    @Test
    void formatoIncorrectoListaLosCamposComoElMockup() {
        PerfilEmpleado perfil = new PerfilEmpleado(usuario(RolUsuario.EMPLEADO));
        ErrorNegocio error = assertThrows(ErrorNegocio.class, () -> perfil.completar(
                datosPersona("10198A4345", "320418"), "Técnico de soporte", null, LocalDate.now()));
        assertEquals("FORMATO_INVALIDO", error.getCodigo());
        assertEquals("Solo números", campos(error).get("Número de documento"));
        assertEquals("10 dígitos", campos(error).get("Teléfono"));
        assertTrue(perfil.estaPendiente());
    }

    @Test
    void soporteTecnicoExigeNivel() {
        PerfilEmpleado perfil = new PerfilEmpleado(usuario(RolUsuario.SOPORTE_TECNICO));
        ErrorNegocio error = assertThrows(ErrorNegocio.class, () -> perfil.completar(
                datosPersona("1019884345", "3204187766"), "Técnico de soporte", null, LocalDate.now()));
        assertTrue(campos(error).containsKey("Nivel de soporte"));
    }

    @Test
    void modificarNoCambiaElDocumentoYNoSePuedeCompletarDosVeces() {
        PerfilEmpleado perfil = new PerfilEmpleado(usuario(RolUsuario.EMPLEADO));
        perfil.completar(datosPersona("1019884345", "3204187766"), "Analista", null, LocalDate.now());
        perfil.modificar(datosPersona("999999", "3001112233"), "Ingeniero", NivelSoporte.NIVEL2);
        assertEquals("1019884345", perfil.getDatosPerfil().getNumeroDocumento());
        assertEquals("Ingeniero", perfil.getCargo());
        assertThrows(ErrorNegocio.class, () -> perfil.completar(datosPersona("1", "1"), "x", null, LocalDate.now()));
    }

    @Test
    void distribuidorPasaAPremiumAlSuperar100Dominios() {
        PerfilDistribuidor perfil = new PerfilDistribuidor(usuario(RolUsuario.DISTRIBUIDOR));
        DatosPerfil datos = new DatosPerfil(null, null, TipoDocumento.NIT, "9015562107", "6017453310",
                "pagos@conectadigital.co", new Direccion(null, null, "Medellín", null, "Calle 10 # 43D-25"));
        perfil.completar(datos, "Conecta Digital S.A.S.", "Paula Andrea Gaitán");
        assertEquals("901.556.210-7", perfil.getDatosPerfil().getNumeroDocumento());
        assertEquals(CategoriaDistribuidor.BASICO, perfil.getCategoria());
        perfil.registrarTotalDominios(100);
        assertEquals(CategoriaDistribuidor.BASICO, perfil.getCategoria());
        perfil.registrarTotalDominios(101);
        assertEquals(CategoriaDistribuidor.PREMIUM, perfil.getCategoria());
        assertEquals(15, perfil.porcentajeComision());
        assertEquals(Integer.valueOf(101), perfil.getDominiosPendientesFacturar());
        assertEquals("Conecta Digital S.A.S.", perfil.getTitular());
    }

    @Test
    void distribuidorExigeNit() {
        PerfilDistribuidor perfil = new PerfilDistribuidor(usuario(RolUsuario.DISTRIBUIDOR));
        ErrorNegocio error = assertThrows(ErrorNegocio.class, () -> perfil.completar(
                datosPersona("1019884345", "3204187766"), "Razón", "Representante"));
        assertTrue(campos(error).containsKey("NIT"));
    }

    @Test
    void inhabilitarDejaElPerfilInactivo() {
        PerfilCliente perfil = new PerfilCliente(usuario(RolUsuario.CLIENTE));
        perfil.completar(datosPersona("1020456789", "3105550142"));
        perfil.desactivar();
        assertFalse(perfil.estaActivo());
        assertThrows(ErrorNegocio.class, () -> perfil.modificar(datosPersona("1020456789", "3105550142")));
    }
}
