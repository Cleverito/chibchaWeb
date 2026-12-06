import { DIGITOS_FRANQUICIA, Franquicia, TipoDocumento } from './modelos/perfil';

/**
 * Las mismas reglas de formato que revisa el backend (DatosPerfil y
 * TarjetaCredito), para marcar los campos antes de enviar el formulario.
 * Cada función devuelve la regla incumplida ("Solo números") o null.
 * Las claves de los errores son las etiquetas de los campos, igual que las
 * que devuelve el backend, para que los dos se muestren en el mismo lugar.
 */
export type Errores = Record<string, string>;

const vacio = (valor: string | null | undefined) => !valor || !valor.trim();

export function obligatorio(valor: string | null | undefined): string | null {
  return vacio(valor) ? 'Obligatorio' : null;
}

export function soloLetras(valor: string | null | undefined): string | null {
  if (vacio(valor)) return 'Obligatorio';
  return /^\p{L}[\p{L} .'-]*$/u.test(valor!.trim()) ? null : 'Solo letras';
}

export function correo(valor: string | null | undefined): string | null {
  if (vacio(valor)) return 'Obligatorio';
  return /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(valor!.trim()) ? null : 'Formato nombre@correo.com';
}

/** "+57 320 418 7766", "3204187766" o "320-418-7766": 10 dígitos sin contar el +57. */
export function telefono(valor: string | null | undefined): string | null {
  if (vacio(valor)) return 'Obligatorio';
  let digitos = valor!.replace(/[\s()-]/g, '');
  if (digitos.startsWith('+57')) digitos = digitos.slice(3);
  else if (digitos.startsWith('57') && digitos.length === 12) digitos = digitos.slice(2);
  return /^\d{10}$/.test(digitos) ? null : '10 dígitos';
}

export function numeroDocumento(tipo: TipoDocumento | null, valor: string | null | undefined): string | null {
  if (vacio(valor)) return 'Obligatorio';
  const limpio = valor!.trim().toUpperCase();
  switch (tipo) {
    case 'CC':
    case 'CE': {
      const digitos = limpio.replace(/[\s.]/g, '');
      if (!/^\d+$/.test(digitos)) return 'Solo números';
      return digitos.length >= 6 && digitos.length <= 10 ? null : 'Entre 6 y 10 dígitos';
    }
    case 'PASAPORTE':
      return /^[A-Z0-9]{6,12}$/.test(limpio.replace(/\s/g, '')) ? null : '6 a 12 letras o números';
    case 'NIT':
      return limpio.replace(/\D/g, '').length === 10 ? null : 'Formato 900.123.456-7';
    default:
      return null;
  }
}

export function dominio(valor: string | null | undefined): string | null {
  if (vacio(valor)) return 'Obligatorio';
  const limpio = valor!.trim().toLowerCase().replace(/^https?:\/\//, '').replace(/^www\./, '').replace(/\/+$/, '');
  return /^(?=.{4,253}$)([a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?\.)+[a-z]{2,24}$/.test(limpio) ? null : 'Formato nombre.com';
}

export function numeroTarjeta(franquicia: Franquicia, valor: string | null | undefined): string | null {
  if (vacio(valor)) return 'Obligatorio';
  const digitos = valor!.replace(/[\s-]/g, '');
  return /^\d+$/.test(digitos) && digitos.length === DIGITOS_FRANQUICIA[franquicia]
    ? null : `${DIGITOS_FRANQUICIA[franquicia]} dígitos`;
}

/** MM/AA y no vencida. */
export function vencimiento(valor: string | null | undefined): string | null {
  if (vacio(valor)) return 'Obligatorio';
  const partes = /^(0[1-9]|1[0-2])\/(\d{2})$/.exec(valor!.trim());
  if (!partes) return 'Formato MM/AA';
  const hoy = new Date();
  const anio = 2000 + Number(partes[2]);
  const mes = Number(partes[1]);
  const vencida = anio < hoy.getFullYear() || (anio === hoy.getFullYear() && mes < hoy.getMonth() + 1);
  return vencida ? 'Tarjeta vencida' : null;
}

/** Junta las reglas: {"Teléfono": "10 dígitos", ...} solo con los campos que fallan. */
export function reunir(reglas: Record<string, string | null>): Errores {
  const errores: Errores = {};
  for (const [campo, regla] of Object.entries(reglas)) {
    if (regla) errores[campo] = regla;
  }
  return errores;
}

export function cvv(valor: string | null | undefined): string | null {
  if (vacio(valor)) return 'Obligatorio';
  return /^\d{3,4}$/.test(valor!.trim()) ? null : '3 o 4 dígitos';
}
