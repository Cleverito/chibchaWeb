/** Cuerpo de error que devuelve el backend (ErrorRespuesta). */
export interface ErrorRespuesta {
  estado: number;
  mensaje: string;
  errores: Record<string, string>;
  fecha: string;
}
