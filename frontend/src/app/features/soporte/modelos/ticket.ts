import { NivelSoporte } from '../../seguridad/modelos/usuario';

/** Tipos de las respuestas de /api/mis-tickets y /api/tickets. */
export type EstadoTicket = 'PENDIENTE' | 'EN_ATENCION' | 'ESCALADO' | 'RESUELTO';

/** PENDIENTE se muestra como "Abierto" (figura 70). */
export const NOMBRE_ESTADO_TICKET: Record<EstadoTicket, string> = {
  PENDIENTE: 'Abierto',
  EN_ATENCION: 'En atención',
  ESCALADO: 'Escalado',
  RESUELTO: 'Resuelto',
};

/** Clase de la insignia de cada estado: punteada, gris, contorno o negra. */
export const CLASE_ESTADO_TICKET: Record<EstadoTicket, string> = {
  PENDIENTE: 'insignia--punteada',
  EN_ATENCION: 'insignia--tenue',
  ESCALADO: 'insignia--contorno',
  RESUELTO: '',
};

export const NOMBRE_NIVEL: Record<NivelSoporte, string> = { NIVEL1: 'Nivel 1', NIVEL2: 'Nivel 2', NIVEL3: 'Nivel 3' };
export const NIVELES: NivelSoporte[] = ['NIVEL1', 'NIVEL2', 'NIVEL3'];

export function siguienteNivel(nivel: NivelSoporte): NivelSoporte | null {
  const i = NIVELES.indexOf(nivel);
  return i >= 0 && i + 1 < NIVELES.length ? NIVELES[i + 1] : null;
}

export interface EventoTicket {
  titulo: string;
  /** "Soporte Nivel 1"; null en "Ticket registrado". */
  autor: string | null;
  comentario: string | null;
  fecha: string;
}

export interface Ticket {
  idTicket: number;
  numero: string;
  asunto: string;
  descripcion: string;
  estado: EstadoTicket;
  nivelActual: NivelSoporte;
  fechaCreacion: string;
  fechaCierre: string | null;
  cliente: string;
  sitioWeb: string | null;
  historial: EventoTicket[];
  puedeAtender: boolean;
  atendidoPor: string | null;
  fechaUltimaAccion: string | null;
}

export interface TicketResumen {
  idTicket: number;
  numero: string;
  asunto: string;
  cliente: string;
  sitioWeb: string | null;
  fechaCreacion: string;
  nivelActual: NivelSoporte;
  estado: EstadoTicket;
  asignadoATuNivel: boolean;
}

export interface ResumenTickets {
  nivel: NivelSoporte;
  porAtenderEnTuNivel: number;
  sinResolver: number;
  sinResolverPorNivel: Record<NivelSoporte, number>;
  resueltosMes: number;
  asignados: TicketResumen[];
}
