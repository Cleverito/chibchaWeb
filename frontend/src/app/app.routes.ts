import { Type } from '@angular/core';
import { Routes } from '@angular/router';

import { RolUsuario } from './core/modelos/rol-usuario';
import { sesionGuard } from './core/guards/sesion.guard';
import { Marco, MarcoSinMenu } from './shared/components/marco/marco';
import { MarcoPublico } from './shared/components/marco-publico/marco-publico';
import { EnConstruccion } from './shared/components/en-construccion/en-construccion';
import { IniciarSesion } from './features/seguridad/components/iniciar-sesion/iniciar-sesion';
import { RecuperarContrasena } from './features/seguridad/components/recuperar-contrasena/recuperar-contrasena';
import { PanelAdmin } from './features/seguridad/components/panel-admin/panel-admin';
import { GestionUsuarios } from './features/seguridad/components/gestion-usuarios/gestion-usuarios';
import { CrearUsuario } from './features/seguridad/components/crear-usuario/crear-usuario';
import { ConsultarUsuario } from './features/seguridad/components/consultar-usuario/consultar-usuario';
import { ModificarUsuario } from './features/seguridad/components/modificar-usuario/modificar-usuario';
import { PanelGestor } from './features/perfiles/components/panel-gestor/panel-gestor';
import { GestionPerfiles } from './features/perfiles/components/gestion-perfiles/gestion-perfiles';
import { ConsultarPerfil } from './features/perfiles/components/consultar-perfil/consultar-perfil';
import { EditarPerfil } from './features/perfiles/components/editar-perfil/editar-perfil';
import { PanelCliente } from './features/perfiles/components/panel-cliente/panel-cliente';
import { MiPerfil } from './features/perfiles/components/mi-perfil/mi-perfil';
import { EditarPerfilPropio } from './features/perfiles/components/editar-perfil-propio/editar-perfil-propio';
import { PanelEmpleado } from './features/perfiles/components/panel-empleado/panel-empleado';
import { Busquedas } from './features/perfiles/components/busquedas/busquedas';
import { DetalleBusqueda } from './features/perfiles/components/detalle-busqueda/detalle-busqueda';
import { PagoCliente } from './features/pagos/components/pago-cliente/pago-cliente';
import { PagoDistribuidor } from './features/pagos/components/pago-distribuidor/pago-distribuidor';
import { PanelDistribuidor } from './features/pagos/components/panel-distribuidor/panel-distribuidor';
import { GestionDominios } from './features/dominios/components/gestion-dominios/gestion-dominios';
import { SolicitudesDominio } from './features/dominios/components/solicitudes-dominio/solicitudes-dominio';
import { DetalleSolicitud } from './features/dominios/components/detalle-solicitud/detalle-solicitud';
import { AtenderSolicitud } from './features/dominios/components/atender-solicitud/atender-solicitud';
import { Comisiones } from './features/comisiones/components/comisiones/comisiones';
import { SoporteCliente } from './features/soporte/components/soporte-cliente/soporte-cliente';
import { PanelSoporte } from './features/soporte/components/panel-soporte/panel-soporte';
import { TicketsSoporte } from './features/soporte/components/tickets-soporte/tickets-soporte';
import { DetalleTicket } from './features/soporte/components/detalle-ticket/detalle-ticket';
import { AtenderTicket } from './features/soporte/components/atender-ticket/atender-ticket';

/**
 * Página de un rol: [ruta, título de la pestaña, componente, datos de la ruta].
 * Sin componente usa EnConstruccion.
 */
type Pagina = [string, string, Type<unknown>?, Record<string, unknown>?];

/** Rutas de un rol: todas pasan por el guard y solo admiten ese rol. */
function rutasDeRol(prefijo: string, roles: RolUsuario[], paginas: Pagina[]): Routes {
  return [
    {
      path: prefijo,
      component: Marco,
      canActivate: [sesionGuard],
      data: { roles },
      children: [
        ...paginas.map(([path, title, component, data]) => ({
          path, title, component: component ?? EnConstruccion, data,
        })),
        { path: '', pathMatch: 'full' as const, redirectTo: paginas[0][0] },
      ],
    },
  ];
}

/*
 * Las pantallas que aún no se implementan usan EnConstruccion. Cada paso
 * del plan reemplaza el componente de sus rutas por la pantalla real.
 * Paso 1: inicio de sesión, recuperar contraseña y gestión de usuarios.
 * Paso 2a: gestión de perfiles de negocio (gestor de perfiles).
 * Paso 2b: perfil propio del cliente.
 * Paso 2c: búsquedas del empleado.
 * Paso 3: pagos del cliente y del distribuidor.
 * Paso 4: solicitudes de dominio (cliente) y su atención (empleado).
 * Paso 5: cheques de comisiones de los distribuidores (empleado).
 * Paso 6: tickets de soporte (cliente y técnico de soporte).
 */
export const routes: Routes = [
  {
    path: '',
    component: MarcoPublico,
    children: [
      { path: 'iniciar-sesion', title: 'Iniciar sesión · ChibchaWeb', component: IniciarSesion },
      { path: 'recuperar-contrasena', title: 'Recuperar contraseña · ChibchaWeb', component: RecuperarContrasena },
      { path: '', pathMatch: 'full', redirectTo: 'iniciar-sesion' },
    ],
  },
  // El cliente que aún no completa su perfil lo hace sin el menú (figura 11).
  {
    path: 'cliente/completar-perfil',
    component: MarcoSinMenu,
    canActivate: [sesionGuard],
    data: { roles: ['CLIENTE'] },
    children: [{ path: '', title: 'Completa tu perfil', component: EditarPerfilPropio, data: { modo: 'completar' } }],
  },
  ...rutasDeRol('cliente', ['CLIENTE'], [
    ['inicio', 'Inicio', PanelCliente],
    ['perfil', 'Mi perfil', MiPerfil],
    ['perfil/modificar', 'Modificar perfil', EditarPerfilPropio, { modo: 'modificar' }],
    ['pagos', 'Pagos', PagoCliente, { modo: 'resumen' }],
    ['pagos/confirmar', 'Confirmar pago', PagoCliente, { modo: 'confirmar' }],
    ['dominios', 'Dominios', GestionDominios, { tipo: 'registro' }],
    ['dominios/transferencia', 'Dominios', GestionDominios, { tipo: 'transferencia' }],
    ['soporte', 'Soporte', SoporteCliente, { tipo: 'registrar' }],
    ['soporte/mis-tickets', 'Mis tickets', SoporteCliente, { tipo: 'mis-tickets' }],
  ]),
  ...rutasDeRol('distribuidor', ['DISTRIBUIDOR'], [
    ['inicio', 'Inicio', PanelDistribuidor],
    ['pagos', 'Pagos', PagoDistribuidor],
  ]),
  ...rutasDeRol('empleado', ['EMPLEADO'], [
    ['inicio', 'Inicio', PanelEmpleado],
    ['busquedas', 'Búsquedas', Busquedas],
    ['busquedas/:id', 'Detalle de perfil', DetalleBusqueda],
    ['dominios', 'Gestión de dominios', SolicitudesDominio],
    ['dominios/:id', 'Solicitud de dominio', DetalleSolicitud],
    ['dominios/:id/atender', 'Atender solicitud', AtenderSolicitud],
    ['comisiones', 'Comisiones', Comisiones],
  ]),
  ...rutasDeRol('gestor', ['GESTOR_PERFILES'], [
    ['inicio', 'Inicio', PanelGestor],
    ['perfiles', 'Gestión de perfiles de negocio', GestionPerfiles],
    ['perfiles/:id', 'Consultar perfil', ConsultarPerfil],
    ['perfiles/:id/completar', 'Crear perfil', EditarPerfil, { modo: 'completar' }],
    ['perfiles/:id/modificar', 'Modificar perfil', EditarPerfil, { modo: 'modificar' }],
  ]),
  ...rutasDeRol('soporte', ['SOPORTE_TECNICO'], [
    ['inicio', 'Inicio', PanelSoporte],
    ['tickets', 'Tickets', TicketsSoporte],
    ['tickets/:id', 'Ticket', DetalleTicket],
    ['tickets/:id/atender', 'Atender ticket', AtenderTicket],
  ]),
  ...rutasDeRol('admin', ['ADMIN_SISTEMA'], [
    ['inicio', 'Inicio', PanelAdmin],
    ['usuarios', 'Gestión de usuarios', GestionUsuarios],
    ['usuarios/crear', 'Crear usuario', CrearUsuario],
    ['usuarios/:id', 'Consultar usuario', ConsultarUsuario],
    ['usuarios/:id/modificar', 'Modificar usuario', ModificarUsuario],
  ]),
  { path: '**', redirectTo: '' },
];
