import { Component, input } from '@angular/core';

import { fechaHora } from '../../../../shared/util/formato';
import { CLASE_ESTADO_TICKET, EstadoTicket, EventoTicket, NOMBRE_ESTADO_TICKET } from '../../modelos/ticket';

/**
 * Historial del ticket como línea de tiempo, del más reciente al más
 * antiguo (figuras 25, 71 y 73). resaltarUltimo rellena el punto de la
 * entrada más reciente.
 */
@Component({
  selector: 'app-historial-ticket',
  template: `
    <ol class="historial">
      @for (e of eventos(); track $index; let primero = $first) {
        <li [class.actual]="primero && resaltarUltimo()">
          <strong>{{ e.titulo }}</strong>
          <small>{{ fecha(e.fecha) }}@if (e.autor) { · {{ e.autor }} }</small>
          @if (e.comentario) { <p>{{ e.comentario }}</p> }
        </li>
      }
    </ol>
  `,
})
export class HistorialTicket {
  readonly eventos = input.required<EventoTicket[]>();
  readonly resaltarUltimo = input(true);
  protected readonly fecha = fechaHora;
}

/** Insignia del estado del ticket: Abierto, En atención, Escalado o Resuelto. */
@Component({
  selector: 'app-estado-ticket',
  template: `<span class="insignia insignia--chica {{ clase[estado()] }}" [class.mayusculas]="mayusculas()">{{ nombre[estado()] }}</span>`,
})
export class EstadoTicketInsignia {
  readonly estado = input.required<EstadoTicket>();
  readonly mayusculas = input(false);
  protected readonly nombre = NOMBRE_ESTADO_TICKET;
  protected readonly clase = CLASE_ESTADO_TICKET;
}
