package com.chibchaweb.perfiles.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.chibchaweb.seguridad.domain.RolUsuario;
import com.chibchaweb.seguridad.domain.Usuario;

class FabricaPerfilTest {

    private final FabricaPerfil fabrica = new FabricaPerfil();

    private static Usuario usuario(RolUsuario rol) {
        return new Usuario("x@x.com", "X", rol, "hash");
    }

    @Test
    void creaElPerfilQueCorrespondeAlRol() {
        assertInstanceOf(PerfilCliente.class, fabrica.crearVacio(usuario(RolUsuario.CLIENTE)));
        assertInstanceOf(PerfilDistribuidor.class, fabrica.crearVacio(usuario(RolUsuario.DISTRIBUIDOR)));
        for (RolUsuario rol : new RolUsuario[] {RolUsuario.EMPLEADO, RolUsuario.GESTOR_PERFILES,
                RolUsuario.SOPORTE_TECNICO, RolUsuario.ADMIN_SISTEMA}) {
            assertInstanceOf(PerfilEmpleado.class, fabrica.crearVacio(usuario(rol)));
        }
    }

    @Test
    void elPerfilNaceVacioYPendiente() {
        Perfil perfil = fabrica.crearVacio(usuario(RolUsuario.DISTRIBUIDOR));
        assertTrue(perfil.estaPendiente());
        assertEquals(null, perfil.getTitular());
        assertEquals(CategoriaDistribuidor.BASICO, ((PerfilDistribuidor) perfil).getCategoria());
    }

    @Test
    void desactivarInhabilitaElPerfil() {
        Perfil perfil = fabrica.crearVacio(usuario(RolUsuario.CLIENTE));
        perfil.desactivar();
        assertEquals(EstadoPerfil.INACTIVO, perfil.getEstado());
    }

    @Test
    void elUltimoNivelDeSoporteNoSePuedeEscalar() {
        assertEquals(NivelSoporte.NIVEL2, NivelSoporte.NIVEL1.siguiente().orElseThrow());
        assertEquals(NivelSoporte.NIVEL3, NivelSoporte.NIVEL2.siguiente().orElseThrow());
        assertTrue(NivelSoporte.NIVEL3.siguiente().isEmpty());
    }
}
