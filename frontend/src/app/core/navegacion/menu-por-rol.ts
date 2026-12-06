import { RolUsuario } from '../modelos/rol-usuario';

export interface OpcionMenu {
  etiqueta: string;
  ruta: string;
}

/**
 * Opciones de la barra superior para cada rol, en el orden de los mockups.
 * Cada actor solo ve las tareas que le corresponden.
 */
export const MENU_POR_ROL: Record<RolUsuario, OpcionMenu[]> = {
  CLIENTE: [
    { etiqueta: 'Inicio', ruta: '/cliente/inicio' },
    { etiqueta: 'Mi perfil', ruta: '/cliente/perfil' },
    { etiqueta: 'Pagos', ruta: '/cliente/pagos' },
    { etiqueta: 'Dominios', ruta: '/cliente/dominios' },
    { etiqueta: 'Soporte', ruta: '/cliente/soporte' },
  ],
  DISTRIBUIDOR: [
    { etiqueta: 'Inicio', ruta: '/distribuidor/inicio' },
    { etiqueta: 'Pagos', ruta: '/distribuidor/pagos' },
  ],
  EMPLEADO: [
    { etiqueta: 'Inicio', ruta: '/empleado/inicio' },
    { etiqueta: 'Búsquedas', ruta: '/empleado/busquedas' },
    { etiqueta: 'Gestión de dominios', ruta: '/empleado/dominios' },
    { etiqueta: 'Comisiones', ruta: '/empleado/comisiones' },
  ],
  GESTOR_PERFILES: [
    { etiqueta: 'Inicio', ruta: '/gestor/inicio' },
    { etiqueta: 'Gestión de perfiles de negocio', ruta: '/gestor/perfiles' },
  ],
  SOPORTE_TECNICO: [
    { etiqueta: 'Inicio', ruta: '/soporte/inicio' },
    { etiqueta: 'Tickets', ruta: '/soporte/tickets' },
  ],
  ADMIN_SISTEMA: [
    { etiqueta: 'Inicio', ruta: '/admin/inicio' },
    { etiqueta: 'Gestión de usuarios', ruta: '/admin/usuarios' },
  ],
};

/** Ruta a la que se llega después de iniciar sesión. */
export function rutaInicio(rol: RolUsuario): string {
  return MENU_POR_ROL[rol][0].ruta;
}
