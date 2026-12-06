import { CategoriaDistribuidor } from '../../perfiles/modelos/perfil';

/** Tipos de las respuestas de /api/comisiones. */
export type EstadoComision = 'PENDIENTE' | 'PAGADA';

export interface Comision {
  idPerfilDistribuidor: number;
  distribuidor: string;
  categoria: CategoriaDistribuidor;
  montoBase: number;
  porcentaje: number;
  montoComision: number;
  estado: EstadoComision;
  /** Solo si ya se pagó. */
  folio: string | null;
}

export interface ComisionesPeriodo {
  periodo: string;
  nombrePeriodo: string;
  periodoInicio: string;
  periodoFin: string;
  comisiones: Comision[];
  cantidadPendientes: number;
  totalPendiente: number;
}

export interface Cheque {
  folio: string;
  nombreBeneficiario: string;
  monto: number;
  fechaEmision: string;
}

export interface ChequesGenerados {
  periodo: string;
  nombrePeriodo: string;
  cheques: Cheque[];
  total: number;
}

export interface ResumenComisiones {
  periodo: string;
  nombrePeriodo: string;
  distribuidores: number;
  total: number;
}
