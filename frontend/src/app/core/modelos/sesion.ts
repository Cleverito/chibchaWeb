import { RolUsuario } from './rol-usuario';

/**
 * Respuesta del backend al iniciar sesión (SesionResponse).
 * nombreMostrado y detalleRol se usan en la barra superior.
 */
export interface Sesion {
  token: string;
  rol: RolUsuario;
  idUsuario: number;
  nombreMostrado: string;
  /** Texto extra junto al rol, por ejemplo "Nivel 2" para soporte técnico. */
  detalleRol?: string;
}
