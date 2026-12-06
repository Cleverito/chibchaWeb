package com.chibchaweb.comisiones.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.chibchaweb.comun.excepcion.ErrorNegocio;
import com.chibchaweb.pagos.domain.PagoDominios;
import com.chibchaweb.perfiles.domain.PerfilDistribuidor;
import com.chibchaweb.perfiles.domain.PerfilEmpleado;
import com.chibchaweb.seguridad.domain.RolUsuario;
import com.chibchaweb.seguridad.domain.Usuario;

class ComisionTest {

    private static final LocalDate INICIO = LocalDate.of(2026, 10, 1);
    private static final LocalDate FIN = LocalDate.of(2026, 10, 31);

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

    private static PerfilDistribuidor distribuidor(long id, int totalDominios) throws Exception {
        PerfilDistribuidor d = new PerfilDistribuidor(
                new Usuario("contacto@redes.co", "Redes Andinas", RolUsuario.DISTRIBUIDOR, "hash"));
        asignar(d, "idPerfil", id);
        asignar(d, "razonSocial", "Redes Andinas S.A.S.");
        d.registrarTotalDominios(totalDominios);
        d.actualizarCategoria();
        return d;
    }

    private static PagoDominios pago(PerfilDistribuidor d, long monto) throws Exception {
        Constructor<PagoDominios> k = PagoDominios.class.getDeclaredConstructor();
        k.setAccessible(true);
        PagoDominios p = k.newInstance();
        asignar(p, "distribuidor", d);
        asignar(p, "monto", BigDecimal.valueOf(monto));
        return p;
    }

    @Test
    void elPorcentajeDependeDeLaCategoria() throws Exception {
        PerfilDistribuidor basico = distribuidor(1, 40);
        Comision c = Comision.calcular(basico, INICIO, FIN, List.of(pago(basico, 280000), pago(basico, 140000)));
        assertEquals(0, new BigDecimal("420000").compareTo(c.getMontoBase()));
        assertEquals(0, new BigDecimal("42000").compareTo(c.getMontoComision()));
        PerfilDistribuidor premium = distribuidor(2, 214);
        Comision p = Comision.calcular(premium, INICIO, FIN, List.of(pago(premium, 1050000)));
        assertEquals(0, new BigDecimal("15").compareTo(p.getPorcentaje()));
        assertEquals(0, new BigDecimal("157500").compareTo(p.getMontoComision()));
    }

    @Test
    void emitirElChequeDejaLaComisionPagadaUnaSolaVez() throws Exception {
        PerfilDistribuidor d = distribuidor(1, 40);
        Comision c = Comision.calcular(d, INICIO, FIN, List.of(pago(d, 280000)));
        PerfilEmpleado empleado = new PerfilEmpleado(
                new Usuario("andres@chibchaweb.co", "Andrés Gómez", RolUsuario.EMPLEADO, "hash"));
        Cheque cheque = Cheque.emitir(c, empleado, fecha -> "CHQ-" + fecha.getYear() + "-0141");
        assertEquals(EstadoComision.PAGADA, c.getEstado());
        assertEquals("Redes Andinas S.A.S.", cheque.getNombreBeneficiario());
        assertEquals(0, new BigDecimal("28000").compareTo(cheque.getMonto()));
        assertEquals("COMISION_PAGADA",
                assertThrows(ErrorNegocio.class, () -> Cheque.emitir(c, empleado, f -> "CHQ-X")).getCodigo());
    }

    @Test
    void sinPagosLaComisionEsCeroYNoSeEmiteCheque() throws Exception {
        PerfilDistribuidor d = distribuidor(1, 40);
        Comision c = Comision.calcular(d, INICIO, FIN, List.of());
        assertEquals(0, BigDecimal.ZERO.compareTo(c.getMontoComision()));
        PerfilEmpleado empleado = new PerfilEmpleado(new Usuario("a@b.co", "A", RolUsuario.EMPLEADO, "h"));
        assertThrows(ErrorNegocio.class, () -> Cheque.emitir(c, empleado, f -> "CHQ"));
    }
}
