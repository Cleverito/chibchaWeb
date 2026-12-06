import { Component, OnInit, inject, input, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';

import { leerError } from '../../../../core/modelos/error-respuesta';
import { Icono } from '../../../../shared/components/icono/icono';
import { Modal } from '../../../../shared/components/modal/modal';
import { fechaHora } from '../../../../shared/util/formato';
import { NOMBRE_NIVEL, Ticket, siguienteNivel } from '../../modelos/ticket';
import { TicketApiService } from '../../services/ticket-api.service';
import { EstadoTicketInsignia, HistorialTicket } from '../comun/historial-ticket';

/**
 * TICK-04 Consultar ticket particular (figuras 71 y 72). Solo el técnico
 * del nivel actual puede atenderlo o escalarlo; en el último nivel,
 * escalar muestra un error (decisión 23).
 */
@Component({
  selector: 'app-detalle-ticket',
  imports: [EstadoTicketInsignia, HistorialTicket, Icono, Modal, RouterLink],
  template: `
    <div class="contenido contenido--angosto">
      <a class="volver" routerLink="/soporte/tickets"><app-icono nombre="atras" [tamano]="16" /> Tickets</a>
      @if (error(); as mensaje) {
        <div class="vacio">{{ mensaje }}</div>
      } @else if (ticket(); as t) {
        <header class="encabezado-pagina">
          <div>
            <h1 class="titulo-pagina">Ticket #{{ t.numero }}</h1>
            <p class="subtitulo-pagina">{{ t.asunto }}</p>
          </div>
          <span class="insignias-ticket">
            <span class="insignia insignia--chica insignia--punteada">{{ nivel[t.nivelActual] }}</span>
            <app-estado-ticket [estado]="t.estado" />
          </span>
        </header>

        <section class="tarjeta">
          <span class="rotulo">Datos del ticket</span>
          <dl class="lista-datos">
            <div class="dato"><dt>Cliente</dt><dd>{{ t.cliente }}</dd></div>
            <div class="dato"><dt>Sitio web afectado</dt><dd>{{ t.sitioWeb ?? '—' }}</dd></div>
            <div class="dato"><dt>Registrado</dt><dd>{{ fecha(t.fechaCreacion) }}</dd></div>
            <div class="dato"><dt>Nivel de servicio actual</dt><dd>{{ nivel[t.nivelActual] }}</dd></div>
          </dl>
        </section>

        <section class="tarjeta">
          <span class="rotulo">Mensaje inicial del cliente</span>
          <p class="asunto-ticket">{{ t.asunto }}</p>
          <p class="mensaje-ticket">{{ t.descripcion }}</p>
        </section>

        <section class="tarjeta">
          <span class="rotulo">Historial del ticket</span>
          <app-historial-ticket [eventos]="t.historial" />
        </section>

        @if (t.estado === 'RESUELTO') {
          <p class="aviso aviso--centrado">
            <app-icono nombre="info" [tamano]="20" />
            <span>Este ticket ya está <strong>resuelto</strong>{{ t.fechaCierre ? ' desde el ' + fecha(t.fechaCierre) : '' }}.</span>
          </p>
        } @else if (!t.puedeAtender) {
          <p class="aviso aviso--centrado">
            <app-icono nombre="candado" [tamano]="20" />
            <span>Este ticket está asignado al <strong>{{ nivel[t.nivelActual] }}</strong>. Solo el equipo de soporte de ese nivel puede atenderlo o escalarlo.</span>
          </p>
        }
        <div class="acciones">
          <button type="button" class="btn btn--secundario" [disabled]="!t.puedeAtender" (click)="escalar(t)">Escalar a siguiente nivel</button>
          <button type="button" class="btn" [disabled]="!t.puedeAtender" (click)="atender(t, false)">Atender ticket</button>
        </div>
      }
    </div>

    @if (ultimoNivel(); as n) {
      <app-modal tipo="alerta" titulo="No es posible escalar el ticket" (aceptar)="ultimoNivel.set(null)">
        <p class="modal-mensaje">El ticket está en el <strong>{{ n }}</strong>, el último nivel de servicio. Resuélvelo en este nivel.</p>
      </app-modal>
    }
  `,
  styles: `
    .insignias-ticket { display: flex; gap: 10px; margin-top: 6px; }
    .aviso { margin-top: 22px; }
  `,
})
export class DetalleTicket implements OnInit {
  private readonly api = inject(TicketApiService);
  private readonly router = inject(Router);

  readonly id = input.required<string>();

  protected readonly ticket = signal<Ticket | null>(null);
  protected readonly error = signal<string | null>(null);
  protected readonly ultimoNivel = signal<string | null>(null);
  protected readonly nivel = NOMBRE_NIVEL;
  protected readonly fecha = fechaHora;

  ngOnInit(): void {
    this.api.consultarTicket(Number(this.id())).subscribe({
      next: (t) => this.ticket.set(t),
      error: (e) => this.error.set(leerError(e).mensaje),
    });
  }

  protected escalar(t: Ticket): void {
    if (!siguienteNivel(t.nivelActual)) {
      this.ultimoNivel.set(NOMBRE_NIVEL[t.nivelActual]);
      return;
    }
    this.atender(t, true);
  }

  protected atender(t: Ticket, escalar: boolean): void {
    this.router.navigate(['/soporte/tickets', t.idTicket, 'atender'], escalar ? { queryParams: { accion: 'escalar' } } : {});
  }
}
