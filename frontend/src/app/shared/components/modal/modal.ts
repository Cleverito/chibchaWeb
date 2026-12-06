import { Component, input, output } from '@angular/core';

/**
 * Ventana modal de los mockups: oscurece la pantalla y muestra al centro
 * un estado de la operación.
 *  - cargando: círculo girando ("Validando tus datos", "Procesando pago").
 *  - exito / error: ícono, título, mensaje y botón "Aceptar".
 *  - confirmar: pregunta con "Cancelar" y el botón de la acción.
 * El contenido extra (por ejemplo, el detalle de un pago) va entre las etiquetas.
 */
export type TipoModal = 'cargando' | 'exito' | 'error' | 'confirmar';

@Component({
  selector: 'app-modal',
  templateUrl: './modal.html',
  styleUrl: './modal.css',
})
export class Modal {
  readonly tipo = input.required<TipoModal>();
  readonly titulo = input.required<string>();
  readonly mensaje = input('');
  readonly textoAceptar = input('Aceptar');
  readonly textoCancelar = input('Cancelar');

  readonly aceptar = output<void>();
  readonly cancelar = output<void>();
}
