/** Roles del sistema; deben coincidir con RolUsuario del backend. */
export type RolUsuario =
  | 'CLIENTE'
  | 'DISTRIBUIDOR'
  | 'EMPLEADO'
  | 'GESTOR_PERFILES'
  | 'SOPORTE_TECNICO'
  | 'ADMIN_SISTEMA';

/** Nombre del rol tal como aparece bajo el nombre del usuario en la barra superior. */
export const NOMBRE_ROL: Record<RolUsuario, string> = {
  CLIENTE: 'Cliente',
  DISTRIBUIDOR: 'Distribuidor',
  EMPLEADO: 'Empleado',
  GESTOR_PERFILES: 'Gestor de perfiles',
  SOPORTE_TECNICO: 'Soporte técnico',
  ADMIN_SISTEMA: 'Administrador del sistema',
};
