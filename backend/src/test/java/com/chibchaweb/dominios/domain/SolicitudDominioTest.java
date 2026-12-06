package com.chibchaweb.dominios.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.chibchaweb.comun.excepcion.ErrorNegocio;
import com.chibchaweb.dominios.infraestructura.GeneradorXmlSolicitudTexto;
import com.chibchaweb.perfiles.domain.PerfilCliente;
import com.chibchaweb.perfiles.domain.PerfilEmpleado;
import com.chibchaweb.seguridad.domain.RolUsuario;
import com.chibchaweb.seguridad.domain.Usuario;

class SolicitudDominioTest {

    private static PerfilCliente cliente() {
        return new PerfilCliente(new Usuario("camila@correo.com", "Camila Herrera", RolUsuario.CLIENTE, "hash"));
    }

    private static PerfilEmpleado empleado() {
        return new PerfilEmpleado(new Usuario("andres@chibchaweb.co", "Andrés Gómez", RolUsuario.EMPLEADO, "hash"));
    }

    /** Sin base de datos los ids son null; se asignan como lo haría JPA. */
    private static void asignarId(Object entidad, String campo, long id) throws Exception {
        Class<?> c = entidad.getClass();
        while (c != null) {
            try {
                Field f = c.getDeclaredField(campo);
                f.setAccessible(true);
                f.set(entidad, id);
                return;
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            }
        }
        throw new NoSuchFieldException(campo);
    }

    private static SolicitudRegistro registro(String... opciones) throws Exception {
        SolicitudRegistro s = new SolicitudRegistro(cliente());
        for (int i = 0; i < opciones.length; i++) {
            s.agregarOpcion(opciones[i], i + 1);
        }
        asignarId(s, "idSolicitud", 12);
        for (OpcionDominio o : s.getOpciones()) {
            asignarId(o, "idOpcion", 100 + o.getPrioridad());
        }
        return s;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, String> campos(ErrorNegocio error) {
        return (Map<String, String>) error.getDatos().get("campos");
    }

    @Test
    void validaElNombreDeLasOpciones() {
        assertTrue(SolicitudDominio.esNombreDominioValido("tienda-camila.com.co"));
        assertFalse(SolicitudDominio.esNombreDominioValido("tienda camila.com"));
        assertFalse(SolicitudDominio.esNombreDominioValido("tiendacamila"));
        SolicitudRegistro s = new SolicitudRegistro(cliente());
        s.agregarOpcion("TiendaCamila.co", 1);
        assertEquals("tiendacamila.co", s.getOpciones().get(0).getNombreDominio());
        ErrorNegocio repetida = assertThrows(ErrorNegocio.class, () -> s.agregarOpcion("tiendacamila.co", 2));
        assertEquals("Repetida", campos(repetida).get("Opción 2"));
        s.agregarOpcion("camilaherrera.com", 2);
        s.agregarOpcion("camila.net", 3);
        assertThrows(ErrorNegocio.class, () -> s.agregarOpcion("otra.com", 3));
    }

    @Test
    void lasOpcionesSeVerificanEnOrdenYLaPrimeraDisponibleQuedaSeleccionada() throws Exception {
        SolicitudRegistro s = registro("tiendacamila.co", "camilaherrera.com", "camila.net");
        ErrorNegocio fueraDeOrden = assertThrows(ErrorNegocio.class, () -> s.verificarOpcion(102L, true));
        assertEquals("ORDEN_DE_PRIORIDAD", fueraDeOrden.getCodigo());
        assertThrows(ErrorNegocio.class, () -> s.enviar(empleado(), new GeneradorXmlSolicitudTexto()));
        s.verificarOpcion(101L, false);
        s.verificarOpcion(102L, true);
        assertEquals("camilaherrera.com", s.dominioATramitar());
        assertTrue(s.siguienteOpcionPorRevisar().isEmpty());
        assertThrows(ErrorNegocio.class, () -> s.verificarOpcion(103L, true));
    }

    @Test
    void enviarGeneraElXmlYDejaLaSolicitudEnviada() throws Exception {
        SolicitudRegistro s = registro("tiendacamila.co", "camilaherrera.com");
        s.verificarOpcion(101L, false);
        s.verificarOpcion(102L, true);
        s.enviar(empleado(), new GeneradorXmlSolicitudTexto());
        assertEquals(EstadoSolicitud.ENVIADA, s.getEstado());
        assertTrue(s.getXmlGenerado().contains("<solicitudDominio id=\"SD-0012\" tipo=\"REGISTRO\">"));
        assertTrue(s.getXmlGenerado().contains("  <dominio>camilaherrera.com</dominio>"));
        assertEquals("camilaherrera.com", DominioTramitado.de(s).getNombreDominio());
        assertThrows(ErrorNegocio.class, () -> s.rechazar(empleado(), "Tarde"));
    }

    @Test
    void sinOpcionesDisponiblesSoloSePuedeRechazarConMotivo() throws Exception {
        SolicitudRegistro s = registro("a1.com", "a2.com");
        s.verificarOpcion(101L, false);
        s.verificarOpcion(102L, false);
        assertTrue(s.opcionesAgotadas());
        assertEquals("SIN_OPCION_DISPONIBLE",
                assertThrows(ErrorNegocio.class, () -> s.enviar(empleado(), new GeneradorXmlSolicitudTexto()))
                        .getCodigo());
        assertEquals("Obligatorio", campos(assertThrows(ErrorNegocio.class, () -> s.rechazar(empleado(), "  ")))
                .get("Motivo del rechazo"));
        s.rechazar(empleado(), "Ninguna de las opciones está disponible.");
        assertEquals(EstadoSolicitud.RECHAZADA, s.getEstado());
        assertThrows(ErrorNegocio.class, () -> DominioTramitado.de(s));
    }

    @Test
    void transferenciaValidaLosCamposYLlevaElCodigoEnElXml() throws Exception {
        ErrorNegocio error = assertThrows(ErrorNegocio.class,
                () -> new SolicitudTransferencia(cliente(), "mariaruiz", ""));
        assertEquals("Formato nombre.com", campos(error).get("Nombre del dominio"));
        assertEquals("Obligatorio", campos(error).get("Código de autorización"));
        SolicitudTransferencia t = new SolicitudTransferencia(cliente(), "www.MariaRuiz.net", "9Kx#p2Rt7Lm");
        asignarId(t, "idSolicitud", 5);
        assertEquals("mariaruiz.net", t.getNombreDominio());
        assertEquals("9Kx••••••••", t.codigoEnmascarado());
        t.enviar(empleado(), new GeneradorXmlSolicitudTexto());
        assertTrue(t.getXmlGenerado().contains("<codigoAutorizacion>9Kx#p2Rt7Lm</codigoAutorizacion>"));
        assertTrue(t.getXmlGenerado().contains("tipo=\"TRANSFERENCIA\""));
    }
}
