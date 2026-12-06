package com.chibchaweb.seguridad.dto;

import java.util.List;

/** Cifras y cuentas recientes del panel principal del administrador. */
public record ResumenUsuariosResponse(long totalCuentas, long clientes, long distribuidores, long empleados,
                                      long perfilesPorCompletar, long cuentasSuspendidas,
                                      List<UsuarioResponse> recientes) {
}
