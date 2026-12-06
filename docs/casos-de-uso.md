# Casos de uso → código

El backend está organizado por los módulos del modelo de clases (`seguridad`, `perfiles`, `hosting`, `pagos`, `dominios`, `comisiones`, `soporte`). Un mismo módulo de clases atiende casos de uso de varios módulos funcionales; esta tabla dice dónde queda cada caso de uso.

Los nombres de métodos y componentes son los del documento "ChibchaWeb — Cambios al modelo de clases para implementación". Los métodos marcados con * aún dependen de una decisión pendiente de ese documento.

Paquete base del backend: `com.chibchaweb`. Componentes del frontend: `frontend/src/app/features/<módulo>/components`.

## Módulo 0 — Control de acceso (AUTH)

| Código | Caso de uso | Actor | Paquete | Servicio.método | Componente Angular |
|---|---|---|---|---|---|
| AUTH-01 | Desplegar interfaz de inicio de sesión | Usuario | — | — | `seguridad/IniciarSesion` |
| AUTH-02 | Iniciar sesión | Usuario | `seguridad` | `AutenticacionService.iniciarSesion` | `seguridad/IniciarSesion` |
| AUTH-03 | Recuperar contraseña | Usuario | `seguridad` | `RecuperacionContrasenaService.solicitarRecuperacion`, `verificarCodigo`, `restablecerContrasena` | `seguridad/RecuperarContrasena` |

## Módulo 1 — Gestión de clientes (GDC)

| Código | Caso de uso | Actor | Paquete | Servicio.método | Componente Angular |
|---|---|---|---|---|---|
| GDC-00 | Desplegar interfaz de gestión de perfil de cliente | Cliente | — | — | `perfiles/PanelCliente`, `perfiles/MiPerfil` |
| GDC-01 | Crear perfil de cliente | Cliente | `perfiles` | `PerfilClienteService.completarPerfil` → `PerfilService.completarPerfilPropio` | `perfiles/EditarPerfilPropio`, `perfiles/FormPerfilPropio` |
| GDC-02 | Modificar perfil de cliente | Cliente | `perfiles` | `PerfilClienteService.modificarPerfil` → `PerfilService.modificarPerfilPropio` | `perfiles/EditarPerfilPropio`, `perfiles/FormPerfilPropio` |
| GDC-03 | Consultar perfil propio de cliente | Cliente | `perfiles` | `PerfilService.consultarPerfilPropio` | `perfiles/MiPerfil` |
| GDC-04 | Validar dirección y tarjeta de crédito | Sistema | `pagos`, `perfiles` | `MedioPagoService.registrarTarjeta` (`ProcesadorPago.verificarTarjeta`), `UsuarioService.registrarIntentoFallido` | — |

## Módulo 2 — Gestión de usuarios por administrador (GDU)

| Código | Caso de uso | Actor | Paquete | Servicio.método | Componente Angular |
|---|---|---|---|---|---|
| GDU-01 | Crear usuario | Administrador | `seguridad` | `UsuarioService.registrarUsuario` (+ `PerfilService.crearPerfilVacio`) | `seguridad/CrearUsuario` |
| GDU-02 | Modificar usuario | Administrador | `seguridad` | `UsuarioService.modificarUsuario` | `seguridad/ModificarUsuario` |
| GDU-03 | Consultar usuario | Administrador | `seguridad` | `UsuarioService.listarUsuarios`, `consultarUsuario`, `resumen` | `seguridad/GestionUsuarios`, `seguridad/ConsultarUsuario`, `seguridad/PanelAdmin` |
| GDU-04 | Eliminar usuario | Administrador | `seguridad` | `UsuarioService.eliminarUsuario` (+ `PerfilService.inhabilitarPerfil`) | `seguridad/EliminarUsuario` |

## Módulo 3 — Consultas y búsquedas (CONS)

| Código | Caso de uso | Actor | Paquete | Servicio.método | Componente Angular |
|---|---|---|---|---|---|
| CONS-00 | Desplegar interfaz de búsqueda | Empleado | — | — | `perfiles/PanelEmpleado`, `perfiles/Busquedas` |
| CONS-01 | Buscar cliente | Empleado | `perfiles` | `PerfilService.buscarPerfiles(CLIENTE, nombre)` | `perfiles/Busquedas` |
| CONS-02 | Buscar empleado | Empleado | `perfiles` | `PerfilService.buscarPerfiles(EMPLEADO, nombre)` | `perfiles/Busquedas` |
| CONS-03 | Buscar distribuidor | Empleado | `perfiles` | `PerfilService.buscarPerfiles(DISTRIBUIDOR, nombre)` | `perfiles/Busquedas` |
| CONS-04 | Consultar detalle de perfil | Empleado | `perfiles` | `PerfilService.consultarDetalleBusqueda` | `perfiles/DetalleBusqueda` |

## Módulo 4 — Gestión de perfiles de negocio (GDP)

| Código | Caso de uso | Actor | Paquete | Servicio.método | Componente Angular |
|---|---|---|---|---|---|
| GDP-00 | Desplegar interfaz de gestión de perfiles | Gestor de perfiles | — | `PerfilService.resumenGestor`, `listarPerfiles` | `perfiles/PanelGestor`, `perfiles/GestionPerfiles` |
| GDP-01 | Completar perfil de empleado | Gestor de perfiles | `perfiles` | `PerfilService.completarPerfilEmpleado` | `perfiles/FormEmpleado` |
| GDP-02 | Modificar perfil de empleado | Gestor de perfiles | `perfiles` | `PerfilService.modificarPerfilEmpleado` | `perfiles/FormEmpleado` |
| GDP-03 | Consultar perfil de empleado | Gestor de perfiles | `perfiles` | `PerfilService.consultarPerfil` | `perfiles/ConsultarPerfil` |
| GDP-04 | Eliminar perfil de empleado | Gestor de perfiles | `perfiles` | `PerfilService.inhabilitarPerfil` | `perfiles/EliminarPerfil` |
| GDP-05 | Completar perfil de distribuidor | Gestor de perfiles | `perfiles` | `PerfilService.completarPerfilDistribuidor` | `perfiles/FormDistribuidor` |
| GDP-06 | Modificar perfil de distribuidor | Gestor de perfiles | `perfiles` | `PerfilService.modificarPerfilDistribuidor` | `perfiles/FormDistribuidor` |
| GDP-07 | Consultar perfil de distribuidor | Gestor de perfiles | `perfiles` | `PerfilService.consultarPerfil` | `perfiles/ConsultarPerfil` |
| GDP-08 | Eliminar perfil de distribuidor | Gestor de perfiles | `perfiles` | `PerfilService.inhabilitarPerfil` | `perfiles/EliminarPerfil` |
| GDP-09 | Completar perfil de cliente (por gestor) | Gestor de perfiles | `perfiles` | `PerfilService.completarPerfilCliente` | `perfiles/FormCliente` |
| GDP-10 | Modificar perfil de cliente (por gestor) | Gestor de perfiles | `perfiles` | `PerfilService.modificarPerfilCliente` | `perfiles/FormCliente` |
| GDP-11 | Consultar perfil de cliente (por gestor) | Gestor de perfiles | `perfiles` | `PerfilService.consultarPerfil` | `perfiles/ConsultarPerfil` |
| GDP-12 | Eliminar perfil de cliente | Gestor de perfiles | `perfiles` | `PerfilService.inhabilitarPerfil` | `perfiles/EliminarPerfil` |

## Módulo 5 — Pagos (PAG)

| Código | Caso de uso | Actor | Paquete | Servicio.método | Componente Angular |
|---|---|---|---|---|---|
| PAG-01 | Consultar monto a cancelar (cliente) | Cliente | `pagos` | `PagoService.consultarMontoHosting` | `pagos/PagoCliente`, `perfiles/PanelCliente` |
| PAG-02 | Realizar pago con tarjeta asociada (cliente) | Cliente | `pagos` | `PagoService.pagarHosting` (Template Method `Pago.registrarResultado`) | `pagos/PagoCliente` |
| PAG-03 | Validar transacción (cliente) | Sistema, entidad financiera | `pagos` | `ProcesadorPago.autorizar` (`ProcesadorPagoSimulado`) | — |
| PAG-04 | Consultar monto a cancelar (distribuidor) | Distribuidor | `pagos` | `PagoService.consultarMontoDominios` | `pagos/PagoDistribuidor`, `pagos/PanelDistribuidor` |
| PAG-05 | Realizar pago con tarjeta asociada (distribuidor) | Distribuidor | `pagos` | `PagoService.pagarDominios` | `pagos/PagoDistribuidor` |
| PAG-06 | Validar transacción (distribuidor) | Sistema, entidad financiera | `pagos` | `ProcesadorPago.autorizar` (`ProcesadorPagoSimulado`) | — |

## Módulo 6 — Gestión de dominios (DOM)

| Código | Caso de uso | Actor | Paquete | Servicio.método | Componente Angular |
|---|---|---|---|---|---|
| DOM-00 | Desplegar interfaz de gestión de dominios | Cliente | — | — | `dominios/GestionDominios` (pestañas registro y transferencia) |
| DOM-01 | Crear solicitud de registro de dominio | Cliente | `dominios` | `SolicitudDominioService.solicitarRegistro` (`SolicitudRegistro.agregarOpcion`) | `dominios/GestionDominios` |
| DOM-02 | Crear solicitud de transferencia de dominio | Cliente | `dominios` | `SolicitudDominioService.solicitarTransferencia` | `dominios/GestionDominios` |
| DOM-03 | Visualizar solicitudes de dominio | Empleado | `dominios` | `SolicitudDominioService.listarSolicitudes`, `resumen` | `dominios/SolicitudesDominio`, `perfiles/PanelEmpleado` |
| DOM-04 | Consultar solicitud particular | Empleado | `dominios` | `SolicitudDominioService.consultarSolicitud` | `dominios/DetalleSolicitud` |
| DOM-05 | Atender solicitud (verificar, aceptar o rechazar) | Empleado | `dominios` | `SolicitudDominioService.verificarOpcion`, `enviarSolicitud`, `rechazarSolicitud` | `dominios/AtenderSolicitud` |
| DOM-06 | Enviar solicitud al registrador | Sistema, registrador externo | `dominios` | `RegistradorDominios.enviar` (`RegistradorDominiosSimulado`, Adapter) | — |
| DOM-07 | Generar XML de solicitud | Sistema | `dominios` | `GeneradorXmlSolicitud.generar` (`GeneradorXmlSolicitudTexto`, Adapter) | — |

## Módulo 7 — Comisiones a distribuidores (COM)

| Código | Caso de uso | Actor | Paquete | Servicio.método | Componente Angular |
|---|---|---|---|---|---|
| COM-01 | Generar cheques de pago de comisiones | Empleado | `comisiones` | `ComisionService.consultarComisiones`, `generarChequesPeriodo` (`Cheque.emitir`, `GeneradorFolio`) | `comisiones/Comisiones`, `perfiles/PanelEmpleado` |
| COM-02 | Calcular comisión de distribuidor | Sistema | `comisiones` | `Comision.calcular` con `PagoService.listarPagosAprobados` (dentro de COM-01) | — |

## Módulo 8 — Migración de datos legados (LEG)

No tiene casos de uso en esta entrega.

## Módulo 9 — Soporte técnico / Tickets (TICK)

| Código | Caso de uso | Actor | Paquete | Servicio.método | Componente Angular |
|---|---|---|---|---|---|
| TICK-01 | Registrar ticket | Cliente | `soporte` | `TicketService.registrarTicket` | `soporte/SoporteCliente` (pestaña Registrar ticket) |
| TICK-02 | Consultar estado de tickets propios | Cliente | `soporte` | `TicketService.listarTicketsCliente` | `soporte/SoporteCliente` (pestaña Mis tickets), `perfiles/PanelCliente` |
| TICK-03 | Visualizar tickets | Soporte técnico | `soporte` | `TicketService.listarTickets`, `resumen` | `soporte/TicketsSoporte`, `soporte/PanelSoporte` |
| TICK-04 | Consultar ticket particular | Soporte técnico | `soporte` | `TicketService.consultarTicket` | `soporte/DetalleTicket` |
| TICK-05 | Atender ticket | Soporte técnico | `soporte` | `TicketService.atenderTicket`, `resolverTicket` (`Ticket.atender`, `resolver`) | `soporte/AtenderTicket` |
| TICK-06 | Escalar ticket a siguiente nivel | Soporte técnico | `soporte` | `TicketService.escalarTicket` (`Ticket.escalar`, `NivelSoporte.siguiente`) | `soporte/AtenderTicket` |
