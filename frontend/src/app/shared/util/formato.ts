/**
 * Formatos de fecha y número tal como aparecen en los mockups
 * ("1 nov 2026", "2 de agosto de 2023", "1 nov 2026, 11:48 a. m.", "1.284").
 * Se escriben a mano para que no dependan del idioma del navegador.
 */
const MESES = ['enero', 'febrero', 'marzo', 'abril', 'mayo', 'junio', 'julio', 'agosto',
  'septiembre', 'octubre', 'noviembre', 'diciembre'];
const MESES_CORTOS = ['ene', 'feb', 'mar', 'abr', 'may', 'jun', 'jul', 'ago', 'sep', 'oct', 'nov', 'dic'];

function aFecha(valor: string | Date | null | undefined): Date | null {
  if (!valor) return null;
  // "2023-08-02" (fecha sin hora): se lee como fecha local, no como medianoche UTC.
  const soloFecha = typeof valor === 'string' ? /^(\d{4})-(\d{2})-(\d{2})$/.exec(valor) : null;
  const fecha = soloFecha
    ? new Date(Number(soloFecha[1]), Number(soloFecha[2]) - 1, Number(soloFecha[3]))
    : valor instanceof Date ? valor : new Date(valor);
  return Number.isNaN(fecha.getTime()) ? null : fecha;
}

/** "1 nov 2026" */
export function fechaCorta(valor: string | Date | null | undefined): string {
  const f = aFecha(valor);
  return f ? `${f.getDate()} ${MESES_CORTOS[f.getMonth()]} ${f.getFullYear()}` : '—';
}

/** "2 de agosto de 2023" */
export function fechaLarga(valor: string | Date | null | undefined): string {
  const f = aFecha(valor);
  return f ? `${f.getDate()} de ${MESES[f.getMonth()]} de ${f.getFullYear()}` : '—';
}

/** "1 nov 2026, 11:48 a. m." */
export function fechaHora(valor: string | Date | null | undefined): string {
  const f = aFecha(valor);
  if (!f) return '—';
  const horas = f.getHours();
  const h12 = horas % 12 === 0 ? 12 : horas % 12;
  const minutos = String(f.getMinutes()).padStart(2, '0');
  return `${fechaCorta(f)}, ${h12}:${minutos} ${horas < 12 ? 'a. m.' : 'p. m.'}`;
}

/** "1 de noviembre de 2026, 10:42 a. m." */
export function fechaHoraLarga(valor: string | Date | null | undefined): string {
  const f = aFecha(valor);
  if (!f) return '—';
  const horas = f.getHours();
  const h12 = horas % 12 === 0 ? 12 : horas % 12;
  return `${fechaLarga(f)}, ${h12}:${String(f.getMinutes()).padStart(2, '0')} ${horas < 12 ? 'a. m.' : 'p. m.'}`;
}

/** "1.284" (separador de miles con punto). */
export function numero(valor: number): string {
  return String(Math.trunc(valor)).replace(/\B(?=(\d{3})+(?!\d))/g, '.');
}

/** "c••••••.herrera@correo.com": deja ver la primera letra y lo que sigue al primer punto. */
export function enmascararCorreo(correo: string): string {
  const [local, dominio] = correo.split('@');
  if (!dominio || local.length < 2) return correo;
  const punto = local.indexOf('.');
  const visible = punto > 1 ? local.slice(punto) : local.slice(-Math.min(3, local.length - 1));
  const ocultos = local.length - 1 - visible.length;
  return `${local[0]}${'•'.repeat(Math.max(ocultos, 3))}${visible}@${dominio}`;
}

/** "09:42" a partir de segundos. */
export function minutosSegundos(segundos: number): string {
  const s = Math.max(0, Math.ceil(segundos));
  return `${String(Math.floor(s / 60)).padStart(2, '0')}:${String(s % 60).padStart(2, '0')}`;
}

/** "2026-11-03" para un input de tipo fecha. */
export function fechaIso(fecha: Date = new Date()): string {
  const mes = String(fecha.getMonth() + 1).padStart(2, '0');
  const dia = String(fecha.getDate()).padStart(2, '0');
  return `${fecha.getFullYear()}-${mes}-${dia}`;
}
