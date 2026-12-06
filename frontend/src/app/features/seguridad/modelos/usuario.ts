import { RolUsuario } from '../../../core/modelos/rol-usuario';

/** Modelos del módulo de seguridad; coinciden con los DTO del backend. */

export type EstadoUsuario = 'ACTIVO' | 'SUSPENDIDO' | 'ELIMINADO';
export type TipoPerfil = 'CLIENTE' | 'DISTRIBUIDOR' | 'EMPLEADO';
export type EstadoPerfil = 'ACTIVO' | 'INACTIVO' | 'PENDIENTE_COMPLETAR';
export type NivelSoporte = 'NIVEL1' | 'NIVEL2' | 'NIVEL3';

export interface PerfilAsociado {
  idPerfil: number;
  tipo: TipoPerfil;
  estado: EstadoPerfil;
  titular: string | null;
  cargo: string | null;
  nivelSoporte: NivelSoporte | null;
}

export interface Usuario {
  idUsuario: number;
  correo: string;
  nombreMostrado: string;
  rol: RolUsuario;
  estado: EstadoUsuario;
  fechaCreacion: string;
  ultimoAcceso: string | null;
  fechaCambioContrasena: string | null;
  sesionesAbiertas: number;
  perfil: PerfilAsociado | null;
}

export interface ResumenUsuarios {
  totalCuentas: number;
  clientes: number;
  distribuidores: number;
  empleados: number;
  perfilesPorCompletar: number;
  cuentasSuspendidas: number;
  recientes: Usuario[];
}

export interface RegistrarUsuario {
  correo: string;
  nombreMostrado: string;
  rol: RolUsuario;
}

export interface ModificarUsuario extends RegistrarUsuario {
  estado: EstadoUsuario;
}

export interface UsuarioCreado {
  idUsuario: number;
  correo: string;
  rol: RolUsuario;
}

export interface UsuarioEliminado {
  correo: string;
  sesionesInvalidadas: number;
  fechaRegistro: string;
}

/** Textos que muestran los mockups para cada valor. */
export const NOMBRE_TIPO_PERFIL: Record<TipoPerfil, string> = {
  CLIENTE: 'Cliente',
  DISTRIBUIDOR: 'Distribuidor',
  EMPLEADO: 'Empleado',
};

export const NOMBRE_ESTADO_PERFIL: Record<EstadoPerfil, string> = {
  ACTIVO: 'Completo',
  INACTIVO: 'Inhabilitado',
  PENDIENTE_COMPLETAR: 'Por completar',
};

export const NOMBRE_ESTADO_USUARIO: Record<EstadoUsuario, string> = {
  ACTIVO: 'Activa',
  SUSPENDIDO: 'Suspendida',
  ELIMINADO: 'Eliminada',
};

export const NOMBRE_NIVEL: Record<NivelSoporte, string> = {
  NIVEL1: 'Nivel 1',
  NIVEL2: 'Nivel 2',
  NIVEL3: 'Nivel 3',
};

/** Roles que se pueden asignar a una cuenta con perfil de empleado. */
export const ROLES_EMPLEADO: RolUsuario[] = ['EMPLEADO', 'GESTOR_PERFILES', 'SOPORTE_TECNICO'];

/** Tipo de perfil de negocio que corresponde a cada rol (igual que RolUsuario del backend). */
export function tipoPerfilDeRol(rol: RolUsuario): TipoPerfil {
  if (rol === 'CLIENTE') return 'CLIENTE';
  if (rol === 'DISTRIBUIDOR') return 'DISTRIBUIDOR';
  return 'EMPLEADO';
}
