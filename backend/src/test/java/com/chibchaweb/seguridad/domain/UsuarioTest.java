package com.chibchaweb.seguridad.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.chibchaweb.comun.excepcion.ErrorNegocio;

/** Reglas de negocio de Usuario: bloqueo, contraseñas, estados y roles. */
class UsuarioTest {

    /** Codificador falso para no depender de BCrypt en la prueba. */
    private static final CodificadorContrasena CODIFICADOR = new CodificadorContrasena() {
        @Override
        public String codificar(String textoPlano) {
            return "hash:" + textoPlano;
        }

        @Override
        public boolean coincide(String textoPlano, String hash) {
            return hash.equals("hash:" + textoPlano);
        }
    };

    private static Usuario usuario(RolUsuario rol) {
        return new Usuario("  Camila.Herrera@Correo.com ", "Camila Herrera", rol, CODIFICADOR.codificar("Clave1234"));
    }

    @Test
    void elCorreoSeGuardaEnMinusculasYSinEspacios() {
        assertEquals("camila.herrera@correo.com", usuario(RolUsuario.CLIENTE).getCorreo());
    }

    @Test
    void verificaLaContrasena() {
        Usuario u = usuario(RolUsuario.CLIENTE);
        assertTrue(u.verificarContrasena("Clave1234", CODIFICADOR));
        assertFalse(u.verificarContrasena("otra", CODIFICADOR));
    }

    @Test
    void alQuintoIntentoFallidoSeBloqueaCincoMinutos() {
        Usuario u = usuario(RolUsuario.CLIENTE);
        LocalDateTime ahora = LocalDateTime.of(2026, 12, 6, 10, 0);
        for (int i = 1; i <= 4; i++) {
            u.registrarIntentoFallido(ahora);
            assertFalse(u.estaBloqueadoTemporalmente(ahora));
            assertEquals(5 - i, u.intentosRestantes());
        }
        u.registrarIntentoFallido(ahora);
        assertTrue(u.estaBloqueadoTemporalmente(ahora));
        assertEquals(300, u.segundosDeBloqueo(ahora));
        assertTrue(u.estaBloqueadoTemporalmente(ahora.plusMinutes(4)));
        assertFalse(u.estaBloqueadoTemporalmente(ahora.plusMinutes(5)));
    }

    @Test
    void despuesDelBloqueoLosIntentosSeCuentanDeNuevo() {
        Usuario u = usuario(RolUsuario.CLIENTE);
        LocalDateTime ahora = LocalDateTime.of(2026, 12, 6, 10, 0);
        for (int i = 0; i < 5; i++) {
            u.registrarIntentoFallido(ahora);
        }
        LocalDateTime despues = ahora.plusMinutes(6);
        u.registrarIntentoFallido(despues);
        assertFalse(u.estaBloqueadoTemporalmente(despues));
        assertEquals(4, u.intentosRestantes());
    }

    @Test
    void reiniciarIntentosQuitaElBloqueo() {
        Usuario u = usuario(RolUsuario.CLIENTE);
        LocalDateTime ahora = LocalDateTime.now();
        for (int i = 0; i < 5; i++) {
            u.registrarIntentoFallido(ahora);
        }
        u.reiniciarIntentos();
        assertFalse(u.estaBloqueadoTemporalmente(ahora));
        assertEquals(5, u.intentosRestantes());
    }

    @Test
    void requisitosDeContrasena() {
        assertTrue(Usuario.cumpleRequisitosContrasena("Camila2026"));
        assertFalse(Usuario.cumpleRequisitosContrasena("camila2026"));   // sin mayúscula
        assertFalse(Usuario.cumpleRequisitosContrasena("CamilaHerrera")); // sin número
        assertFalse(Usuario.cumpleRequisitosContrasena("Cam1"));          // corta
        assertFalse(Usuario.cumpleRequisitosContrasena(null));
    }

    @Test
    void laContrasenaTemporalCumpleLosRequisitos() {
        for (int i = 0; i < 200; i++) {
            assertTrue(Usuario.cumpleRequisitosContrasena(Usuario.generarContrasenaTemporal()));
        }
    }

    @Test
    void cambiarContrasenaRechazaLaQueNoCumple() {
        Usuario u = usuario(RolUsuario.CLIENTE);
        ErrorNegocio error = assertThrows(ErrorNegocio.class, () -> u.cambiarContrasena("sinmayuscula1", CODIFICADOR));
        assertEquals("CONTRASENA_NO_CUMPLE", error.getCodigo());
        assertTrue(u.verificarContrasena("Clave1234", CODIFICADOR));

        u.cambiarContrasena("NuevaClave9", CODIFICADOR);
        assertTrue(u.verificarContrasena("NuevaClave9", CODIFICADOR));
    }

    @Test
    void soloSePermiteUnRolDelMismoTipoDePerfil() {
        Usuario empleado = usuario(RolUsuario.EMPLEADO);
        empleado.asignarRol(RolUsuario.SOPORTE_TECNICO);
        assertEquals(RolUsuario.SOPORTE_TECNICO, empleado.getRol());

        ErrorNegocio error = assertThrows(ErrorNegocio.class, () -> empleado.asignarRol(RolUsuario.CLIENTE));
        assertEquals("ROL_INCOMPATIBLE", error.getCodigo());
        assertThrows(ErrorNegocio.class, () -> usuario(RolUsuario.CLIENTE).asignarRol(RolUsuario.DISTRIBUIDOR));
    }

    @Test
    void estadosDeLaCuenta() {
        Usuario u = usuario(RolUsuario.CLIENTE);
        assertTrue(u.estaActivo());
        u.suspender();
        assertEquals(EstadoUsuario.SUSPENDIDO, u.getEstado());
        u.reactivar();
        assertTrue(u.estaActivo());
        u.eliminar();
        assertTrue(u.estaEliminado());
        u.reactivar(); // una cuenta eliminada no se puede reactivar
        assertTrue(u.estaEliminado());
    }

    @Test
    void sesionesAbiertasSegunElUltimoAcceso() {
        Usuario u = usuario(RolUsuario.CLIENTE);
        assertEquals(0, u.sesionesAbiertas(8));
        u.registrarAcceso();
        assertEquals(1, u.sesionesAbiertas(8));
        u.suspender();
        assertEquals(0, u.sesionesAbiertas(8));
    }
}
