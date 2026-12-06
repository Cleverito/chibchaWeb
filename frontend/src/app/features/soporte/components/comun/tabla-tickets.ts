import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';

import { fechaCorta } from '../../../../shared/util/formato';
import { NOMBRE_NIVEL, TicketResumen } from '../../modelos/ticket';
import { EstadoTicketInsignia } from './historial-ticket';

/** Tabla de tickets del técnico (figuras 69 y 70); resalta los asignados a su nivel. */
@Component({
  selector: 'app-tabla-tickets',
  imports: [EstadoTicketInsignia, RouterLink],
  template: `
    <table class="tabla tabla-tickets">
      <thead>
        <tr>
          <th>Ticket</th><th>Asunto</th><th>Cliente</th><th>Creado</th><th>Nivel</th><th>Estado</th>
          <th><span class="oculto-visual">Acciones</span></th>
        </tr>
      </thead>
      <tbody>
        @for (t of tickets(); track t.idTicket) {
          <tr [class.resaltada]="resaltar() && t.asignadoATuNivel">
            <td class="destacado">#{{ t.numero }}</td>
            <td>{{ t.asunto }}</td>
            <td>{{ t.cliente }}</td>
            <td class="fecha">{{ fecha(t.fechaCreacion) }}</td>
            <td [class.destacado]="t.asignadoATuNivel">{{ nivel[t.nivelActual] }}</td>
            <td><app-estado-ticket [estado]="t.estado" /></td>
            <td class="enlaces ver"><a [routerLink]="['/soporte/tickets', t.idTicket]">Ver detalle</a></td>
          </tr>
        }
      </tbody>
    </table>
  `,
})
export class TablaTickets {
  readonly tickets = input.required<TicketResumen[]>();
  readonly resaltar = input(true);
  protected readonly nivel = NOMBRE_NIVEL;
  protected readonly fecha = fechaCorta;
}
