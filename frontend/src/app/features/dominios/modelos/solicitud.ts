/** Tipos de las respuestas de /api/mis-dominios y /api/solicitudes-dominio. */
export type TipoTramite = 'REGISTRO' | 'TRANSFERENCIA';
export type EstadoSolicitud = 'PENDIENTE' | 'ENVIADA' | 'RECHAZADA';
export type EstadoVerificacion = 'PENDIENTE' | 'DISPONIBLE' | 'NO_DISPONIBLE';

export const NOMBRE_TRAMITE: Record<TipoTramite, string> = {
  REGISTRO: 'Registro',
  TRANSFERENCIA: 'Transferencia',
};

export const NOMBRE_ESTADO_SOLICITUD: Record<EstadoSolicitud, string> = {
  PENDIENTE: 'Pendiente',
  ENVIADA: 'Enviada',
  RECHAZADA: 'Rechazada',
};

/** Extensiones del selector de DOM-01 (figura 22). */
export const EXTENSIONES = ['.com', '.co', '.com.co', '.net', '.org', '.online', '.store'];

export interface OpcionDominio {
  idOpcion: number;
  nombreDominio: string;
  prioridad: number;
  estadoVerificacion: EstadoVerificacion;
  seleccionada: boolean;
}

export interface SolicitudResumen {
  idSolicitud: number;
  numero: string;
  tipo: TipoTramite;
  estado: EstadoSolicitud;
  fechaSolicitud: string;
  nombreSolicitante: string;
  dominio: string | null;
  opcionesAdicionales: number;
}

export interface SolicitudDetalle {
  idSolicitud: number;
  numero: string;
  tipo: TipoTramite;
  estado: EstadoSolicitud;
  fechaSolicitud: string;
  nombreSolicitante: string;
  correoSolicitante: string;
  /** Solo en registro. */
  opciones: OpcionDominio[] | null;
  /** Solo en transferencia. */
  nombreDominio: string | null;
  codigoAutorizacion: string | null;
  dominioEnviado: string | null;
  motivoRechazo: string | null;
  atendidaPor: string | null;
  fechaAtencion: string | null;
  fechaEnvio: string | null;
  xmlGenerado: string | null;
}

export interface ResumenSolicitudes {
  pendientes: number;
  pendientesRegistro: number;
  pendientesTransferencia: number;
  enviadasMes: number;
}
