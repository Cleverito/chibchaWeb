import { Component, input, output } from '@angular/core';

import { Icono, NombreIcono } from '../icono/icono';

/**
 * Ventana modal de los mockups: oscurece la pantalla y muestra al centro
 * el resultado de una operación.
 *  - cargando: texto con un círculo girando abajo ("Ingresando a tu panel…").
 *  - procesando: círculo girando grande arriba, sin botones ("Validando tus datos").
 *  - exito: ícono negro relleno con ✓ y botón "Aceptar".
 *  - alerta: ícono de contorno (!, candado o ✕) y botón "Aceptar".
 *  - confirmar: título a la izquierda, sin ícono, con "Cancelar" y la acción.
 *  - pregunta: centrado, con ícono de contorno, "Cancelar" y la acción ("¿Confirmas el pago?").
 * El mensaje y el detalle van entre las etiquetas (clases modal-mensaje,
 * modal-filas y modal-nota).
 */
export type TipoModal = 'cargando' | 'procesando' | 'exito' | 'alerta' | 'confirmar' | 'pregunta';

@Component({
  selector: 'app-modal',
  imports: [Icono],
  templateUrl: './modal.html',
  styleUrl: './modal.css',
})
export class Modal {
  readonly tipo = input.required<TipoModal>();
  readonly titulo = input.required<string>();
  /** Ícono de contorno para las alertas. */
  readonly icono = input<NombreIcono>('alerta');
  readonly textoAceptar = input('Aceptar');
  readonly textoCancelar = input('Cancelar');
  /** Ícono del botón de la acción (candado en "Confirmar pago"). */
  readonly iconoAceptar = input<NombreIcono | null>(null);
  /** Muestra el botón Aceptar (en "cargando" nunca se muestra). */
  readonly conBoton = input(true);
  /** En "cargando": muestra el ícono de éxito (bienvenida después de iniciar sesión). */
  readonly iconoExito = input(false);

  readonly aceptar = output<void>();
  readonly cancelar = output<void>();
}
