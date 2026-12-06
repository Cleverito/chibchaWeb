import { RolUsuario } from '../../../core/modelos/rol-usuario';
import { EstadoUsuario, NivelSoporte } from '../../seguridad/modelos/usuario';

/** Modelos del módulo de perfiles; coinciden con los DTO del backend. */

export type TipoPerfil = 'EMPLEADO' | 'DISTRIBUIDOR' | 'CLIENTE';
export type EstadoPerfil = 'ACTIVO' | 'INACTIVO' | 'PENDIENTE_COMPLETAR';
export type TipoDocumento = 'CC' | 'CE' | 'PASAPORTE' | 'NIT';
export type CategoriaDistribuidor = 'BASICO' | 'PREMIUM';
export type NombrePlan = 'PLATA' | 'ORO' | 'PLATINO';
export type Periodicidad = 'MENSUAL' | 'TRIMESTRAL' | 'SEMESTRAL' | 'ANUAL';
export type Plataforma = 'WINDOWS' | 'UNIX';
export type Franquicia = 'VISA' | 'MASTERCARD' | 'DINERS';
export type OrigenBaja = 'SOLICITUD_CLIENTE' | 'DECISION_ADMINISTRADOR';

export interface PerfilResumen {
  idPerfil: number;
  tipo: TipoPerfil;
  estado: EstadoPerfil;
  nombre: string;
  tipoDocumento: TipoDocumento | null;
  numeroDocumento: string | null;
  correoUsuario: string;
  correoContacto: string | null;
  fechaCreacion: string;
  cargo: string | null;
  nivelSoporte: NivelSoporte | null;
  categoria: CategoriaDistribuidor | null;
  totalDominios: number | null;
  plan: NombrePlan | null;
  periodicidad: Periodicidad | null;
}

export interface ResumenPerfiles {
  porCompletar: number;
  activos: number;
  empleadosActivos: number;
  distribuidoresActivos: number;
  clientesActivos: number;
  modificacionesMes: number;
  pendientes: PerfilResumen[];
}

export interface MedioPago {
  idMedioPago: number;
  titular: string;
  franquicia: Franquicia | null;
  ultimosDigitos: string | null;
  vencimiento: string | null;
  verificada: boolean;
  activo: boolean;
}

export interface SitioWeb {
  idSitio: number;
  nombreDominio: string;
  plataforma: Plataforma;
  estado: string;
}

export interface DatosPerfil {
  nombres: string | null;
  apellidos: string | null;
  tipoDocumento: TipoDocumento | null;
  numeroDocumento: string | null;
  correoContacto: string | null;
  telefono: string | null;
  pais: string | null;
  departamento: string | null;
  ciudad: string | null;
  codigoPostal: string | null;
  direccion: string | null;
}

export interface PerfilDetalle {
  idPerfil: number;
  tipo: TipoPerfil;
  estado: EstadoPerfil;
  titular: string;
  cuenta: {
    idUsuario: number;
    correo: string;
    nombreMostrado: string;
    rol: RolUsuario;
    estado: EstadoUsuario;
    fechaCreacion: string;
  };
  datos: DatosPerfil | null;
  empleado: { cargo: string | null; nivelSoporte: NivelSoporte | null; fechaIngreso: string | null } | null;
  distribuidor: {
    razonSocial: string | null;
    representanteLegal: string | null;
    categoria: CategoriaDistribuidor;
    porcentajeComision: number;
    totalDominios: number;
    dominiosPendientesFacturar: number;
    fechaCategoria: string | null;
    tarjeta: MedioPago | null;
  } | null;
  cliente: {
    plan: NombrePlan | null;
    periodicidad: Periodicidad | null;
    precio: number | null;
    fechaProximoVencimiento: string | null;
    tarjeta: MedioPago | null;
    sitios: SitioWeb[];
  } | null;
  historial: { fecha: string; descripcion: string; autor: string }[];
}

export interface TarjetaSolicitud {
  titular: string;
  numero: string;
  franquicia: Franquicia;
  /** MM/AA */
  fechaExpiracion: string;
  /** Solo para la verificación; el backend no lo guarda. */
  cvv?: string | null;
}

export interface PerfilEmpleadoSolicitud {
  datos: DatosPerfil;
  cargo: string;
  nivelSoporte: NivelSoporte | null;
  fechaIngreso: string | null;
}

export interface PerfilDistribuidorSolicitud {
  datos: DatosPerfil;
  razonSocial: string;
  representanteLegal: string;
  tarjeta: TarjetaSolicitud | null;
  totalDominios: number | null;
}

export interface PerfilClienteSolicitud {
  datos: DatosPerfil;
  sitioWeb: { nombreDominio: string; plataforma: Plataforma } | null;
  tarjeta: TarjetaSolicitud | null;
  plan: NombrePlan | null;
  periodicidad: Periodicidad | null;
}

export interface PerfilInhabilitado {
  titular: string;
  estadoPerfil: EstadoPerfil;
  estadoCuenta: EstadoUsuario;
  sesionesCerradas: number;
  fechaRegistro: string;
}

/** Textos que muestran los mockups. */
export const NOMBRE_TIPO: Record<TipoPerfil, string> = {
  EMPLEADO: 'Empleado',
  DISTRIBUIDOR: 'Distribuidor',
  CLIENTE: 'Cliente',
};

/** "Empleados", "Distribuidores", "Clientes" (pestañas y migas de pan). */
export const NOMBRE_TIPO_PLURAL: Record<TipoPerfil, string> = {
  EMPLEADO: 'Empleados',
  DISTRIBUIDOR: 'Distribuidores',
  CLIENTE: 'Clientes',
};

export const NOMBRE_ESTADO: Record<EstadoPerfil, string> = {
  ACTIVO: 'Activo',
  INACTIVO: 'Inactivo',
  PENDIENTE_COMPLETAR: 'Por completar',
};

export const TIPOS_DOCUMENTO_PERSONA: { valor: TipoDocumento; nombre: string }[] = [
  { valor: 'CC', nombre: 'Cédula de ciudadanía' },
  { valor: 'CE', nombre: 'Cédula de extranjería' },
  { valor: 'PASAPORTE', nombre: 'Pasaporte' },
];

export const ABREVIATURA_DOCUMENTO: Record<TipoDocumento, string> = {
  CC: 'C.C.',
  CE: 'C.E.',
  PASAPORTE: 'Pas.',
  NIT: 'NIT',
};

export const NOMBRE_CATEGORIA: Record<CategoriaDistribuidor, string> = { BASICO: 'Básico', PREMIUM: 'Premium' };
export const COMISION_CATEGORIA: Record<CategoriaDistribuidor, number> = { BASICO: 10, PREMIUM: 15 };
export const UMBRAL_PREMIUM = 100;

export const NOMBRE_PLAN: Record<NombrePlan, string> = { PLATA: 'Plata', ORO: 'Oro', PLATINO: 'Platino' };
export const NOMBRE_PERIODICIDAD: Record<Periodicidad, string> = {
  MENSUAL: 'Mensual',
  TRIMESTRAL: 'Trimestral',
  SEMESTRAL: 'Semestral',
  ANUAL: 'Anual',
};
export const NOMBRE_PLATAFORMA: Record<Plataforma, string> = { WINDOWS: 'Windows', UNIX: 'Unix' };
export const NOMBRE_FRANQUICIA: Record<Franquicia, string> = { VISA: 'Visa', MASTERCARD: 'Mastercard', DINERS: 'Diners' };
export const DIGITOS_FRANQUICIA: Record<Franquicia, number> = { VISA: 16, MASTERCARD: 16, DINERS: 14 };

export const CARGOS = [
  'Técnico de soporte',
  'Analista de soporte',
  'Ingeniero de soporte',
  'Analista de dominios',
  'Analista de pagos',
  'Gestor de perfiles',
  'Coordinador de operaciones',
];

export const PAISES = ['Colombia', 'Ecuador', 'Perú', 'Venezuela', 'Panamá', 'México', 'Chile', 'Argentina', 'España'];

/** "C.C. 52987456"; el NIT se muestra sin prefijo en las tablas de distribuidores. */
export function documento(tipo: TipoDocumento | null, numero: string | null): string {
  if (!tipo || !numero) return '—';
  return tipo === 'NIT' ? numero : `${ABREVIATURA_DOCUMENTO[tipo]} ${numero}`;
}

/** "Carrera 7 # 45-12, Bogotá" con la ciudad solo si no está ya en la dirección. */
export function direccionCompleta(datos: DatosPerfil | null): string {
  if (!datos?.direccion) return '—';
  const ciudad = datos.ciudad && !datos.direccion.toLowerCase().includes(datos.ciudad.toLowerCase())
    ? `, ${datos.ciudad}` : '';
  return datos.direccion + ciudad;
}
