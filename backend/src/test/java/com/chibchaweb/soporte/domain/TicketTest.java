package com.chibchaweb.soporte.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Field;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.chibchaweb.comun.excepcion.ErrorNegocio;
import com.chibchaweb.hosting.domain.Plataforma;
import com.chibchaweb.hosting.domain.SitioWeb;
import com.chibchaweb.perfiles.domain.NivelSoporte;
import com.chibchaweb.perfiles.domain.PerfilCliente;
import com.chibchaweb.perfiles.domain.PerfilEmpleado;
import com.chibchaweb.seguridad.domain.RolUsuario;
import com.chibchaweb.seguridad.domain.Usuario;

class TicketTest {

    private static void asignar(Object o, String campo, Object valor) throws Exception {
        Class<?> c = o.getClass();
        while (c != null) {
            try {
                Field f = c.getDeclaredField(campo);
                f.setAccessible(true);
                f.set(o, valor);
                return;
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            }
        }
        throw new NoSuchFieldException(campo);
    }

    private static PerfilCliente cliente() throws Exception {
        PerfilCliente c = new PerfilCliente(new Usuario("camila@correo.com", "Camila", RolUsuario.CLIENTE, "h"));
        asignar(c, "idPerfil", 7L);
        return c;
    }

    private static PerfilEmpleado tecnico(NivelSoporte nivel) throws Exception {
        PerfilEmpleado e = new PerfilEmpleado(new Usuario("t@chibchaweb.co", "Julián Pardo", RolUsuario.SOPORTE_TECNICO, "h"));
        asignar(e, "nivelSoporte", nivel);
        return e;
    }

    private static Ticket ticket() throws Exception {
        PerfilCliente c = cliente();
        Ticket t = new Ticket(c, new SitioWeb(7L, "tiendacamila.com", Plataforma.UNIX), "El sitio muestra error 500",
                "Desde ayer aparece Error 500.");
        asignar(t, "idTicket", 318L);
        return t;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, String> campos(ErrorNegocio e) {
        return (Map<String, String>) e.getDatos().get("campos");
    }

    @Test
    void registrarValidaLosCamposYEmpiezaEnNivel1() throws Exception {
        ErrorNegocio e = assertThrows(ErrorNegocio.class, () -> new Ticket(cliente(), null, " ", ""));
        assertEquals(3, campos(e).size());
        ErrorNegocio ajeno = assertThrows(ErrorNegocio.class, () -> new Ticket(cliente(),
                new SitioWeb(99L, "otro.com", Plataforma.UNIX), "Asunto", "Descripción"));
        assertEquals("No es uno de tus sitios", campos(ajeno).get("Sitio web afectado"));
        Ticket t = ticket();
        assertEquals(EstadoTicket.PENDIENTE, t.getEstado());
        assertEquals(NivelSoporte.NIVEL1, t.getNivelActual());
        assertEquals("TK-0318", t.numero());
    }

    @Test
    void soloElNivelActualLoAtiendeYEscalarLoPasaAlSiguiente() throws Exception {
        Ticket t = ticket();
        assertEquals("NIVEL_NO_ASIGNADO",
                assertThrows(ErrorNegocio.class, () -> t.atender(tecnico(NivelSoporte.NIVEL2))).getCodigo());
        PerfilEmpleado n1 = tecnico(NivelSoporte.NIVEL1);
        t.atender(n1);
        t.atender(n1);
        assertEquals(1, t.getSeguimientos().size());
        assertEquals(EstadoTicket.EN_ATENCION, t.getEstado());
        assertEquals("Obligatorio", campos(assertThrows(ErrorNegocio.class, () -> t.escalar(n1, " ")))
                .get("Diagnóstico y motivo del escalamiento"));
        t.escalar(n1, "Se requiere revisión del servidor.");
        assertEquals(NivelSoporte.NIVEL2, t.getNivelActual());
        assertEquals(EstadoTicket.ESCALADO, t.getEstado());
        assertEquals(NivelSoporte.NIVEL1, t.getSeguimientos().get(1).getNivel());
    }

    @Test
    void enElUltimoNivelNoSePuedeEscalarYResolverLoCierra() throws Exception {
        Ticket t = ticket();
        t.escalar(tecnico(NivelSoporte.NIVEL1), "Pasa a Nivel 2.");
        t.escalar(tecnico(NivelSoporte.NIVEL2), "Pasa a Nivel 3.");
        PerfilEmpleado n3 = tecnico(NivelSoporte.NIVEL3);
        assertEquals("ULTIMO_NIVEL", assertThrows(ErrorNegocio.class, () -> t.escalar(n3, "No se puede")).getCodigo());
        t.resolver(n3, "Reemplazamos el disco del servidor.");
        assertEquals(EstadoTicket.RESUELTO, t.getEstado());
        assertNotNull(t.getFechaCierre());
        assertEquals("TICKET_RESUELTO", assertThrows(ErrorNegocio.class, () -> t.atender(n3)).getCodigo());
    }
}
