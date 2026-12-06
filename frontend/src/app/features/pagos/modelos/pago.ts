import { CategoriaDistribuidor, Franquicia, MedioPago, NombrePlan, Periodicidad } from '../../perfiles/modelos/perfil';

/** Modelos del módulo de pagos; coinciden con MontoResponse y PagoResponse del backend. */

export type EstadoPago = 'PENDIENTE' | 'APROBADO' | 'FALLIDO';

export interface Monto {
  monto: number;
  moneda: string;
  concepto: string;
  tarjeta: MedioPago | null;
  puedePagar: boolean;
  motivoNoPago: string | null;
  plan: NombrePlan | null;
  periodicidad: Periodicidad | null;
  fechaLimite: string | null;
  periodoInicio: string | null;
  periodoFin: string | null;
  cantidadDominios: number | null;
  costoUnitario: number | null;
  tarifaVigenteDesde: string | null;
  categoria: CategoriaDistribuidor | null;
  porcentajeComision: number | null;
  totalDominios: number | null;
}

export interface ResultadoPago {
  idPago: number;
  estado: EstadoPago;
  monto: number;
  moneda: string;
  tarjeta: string;
  franquicia: Franquicia;
  ultimosDigitos: string;
  codigoAutorizacion: string | null;
  motivoRechazo: string | null;
  fecha: string;
  fechaProximoVencimiento: string | null;
  cantidadDominios: number | null;
  saldoPendiente: number | null;
}

/** "VISA", "MC" o "DINERS", como en el recuadro de la tarjeta de los mockups. */
export const SIGLA_FRANQUICIA: Record<Franquicia, string> = { VISA: 'VISA', MASTERCARD: 'MC', DINERS: 'DINERS' };
