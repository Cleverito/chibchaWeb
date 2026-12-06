import { HttpErrorResponse } from '@angular/common/http';

/** Cuerpo de error que devuelve el backend (ErrorRespuesta). */
export interface ErrorRespuesta {
  estado: number;
  /** Código de la regla de negocio, por ejemplo CREDENCIALES_INVALIDAS. */
  codigo: string | null;
  mensaje: string;
  /** Errores por campo (validación del formulario). */
  errores: Record<string, string>;
  /** Datos extra del error, por ejemplo intentosRestantes. */
  datos: Record<string, unknown>;
  fecha: string;
}

/**
 * Convierte el error HTTP en ErrorRespuesta. Si el backend no respondió
 * (apagado o sin red) devuelve un error genérico con estado 0.
 */
export function leerError(error: unknown): ErrorRespuesta {
  // Estado 0: la petición no obtuvo respuesta (backend apagado, sin red o
  // bloqueada por CORS). En ese caso error.error es el evento del navegador.
  const conRespuesta = error instanceof HttpErrorResponse && error.status !== 0;
  if (conRespuesta && error.error && typeof error.error === 'object' && 'mensaje' in error.error) {
    const cuerpo = error.error as Partial<ErrorRespuesta>;
    return {
      estado: error.status,
      codigo: cuerpo.codigo ?? null,
      mensaje: cuerpo.mensaje ?? 'Ocurrió un error inesperado.',
      errores: cuerpo.errores ?? {},
      datos: cuerpo.datos ?? {},
      fecha: cuerpo.fecha ?? '',
    };
  }
  const sinConexion = error instanceof HttpErrorResponse && error.status === 0;
  return {
    estado: error instanceof HttpErrorResponse ? error.status : 0,
    codigo: sinConexion ? 'SIN_CONEXION' : null,
    mensaje: sinConexion
      ? 'No se pudo conectar con el servidor. Verifica que el backend esté en ejecución.'
      : 'Ocurrió un error inesperado. Inténtalo de nuevo.',
    errores: {},
    datos: {},
    fecha: '',
  };
}
