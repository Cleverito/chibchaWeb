import { Component, OnInit, computed, inject, signal } from '@angular/core';

import { leerError } from '../../../../core/modelos/error-respuesta';
import { SesionService } from '../../../../core/services/sesion.service';
import { NivelSoporte } from '../../../seguridad/modelos/usuario';
import { EstadoTicket, NIVELES, NOMBRE_ESTADO_TICKET, NOMBRE_NIVEL, TicketResumen } from '../../modelos/ticket';
import { TicketApiService } from '../../services/ticket-api.service';
import { TablaTickets } from '../comun/tabla-tickets';

/** TICK-03 Visualizar tickets (figura 70): todos, filtrados por nivel y estado. */
@Component({
  selector: 'app-tickets-soporte',
  imports: [TablaTickets],
  template: `
    <div class="contenido">
      <header class="encabezado-pagina">
        <div>
          <h1 class="titulo-pagina">Tickets</h1>
          <p class="subtitulo-pagina">
            Todos los tickets registrados por los clientes. Solo puedes atender los asignados a tu nivel de servicio{{ miNivel() ? ' (' + miNivel() + ')' : '' }}.
          </p>
        </div>
      </header>

      <div class="filtros-tickets">
        <div class="pestanas" role="tablist" aria-label="Nivel de servicio">
          <button type="button" role="tab" [class.activa]="nivel() === null" (click)="nivel.set(null)">
            Todos@if (tickets(); as l) { ({{ l.length }}) }
          </button>
          @for (n of niveles; track n) {
            <button type="button" role="tab" [class.activa]="nivel() === n" (click)="nivel.set(n)">{{ nombreNivel[n] }}</button>
          }
        </div>
        <div class="campo">
          <select aria-label="Estado" (change)="elegirEstado($event)">
            <option value="">Estado: todos</option>
            @for (e of estados; track e) { <option [value]="e">{{ nombreEstado[e] }}</option> }
          </select>
        </div>
      </div>

      @if (error(); as mensaje) {
        <div class="vacio">{{ mensaje }}</div>
      } @else if (tickets()) {
        @if (filtrados().length === 0) {
          <div class="vacio">No hay tickets con estos filtros.</div>
        } @else {
          <app-tabla-tickets [tickets]="filtrados()" />
          <p class="pie-tabla">Las filas resaltadas son tickets asignados a tu nivel.</p>
        }
      }
    </div>
  `,
})
export class TicketsSoporte implements OnInit {
  private readonly api = inject(TicketApiService);
  private readonly sesion = inject(SesionService);

  protected readonly niveles = NIVELES;
  protected readonly estados: EstadoTicket[] = ['PENDIENTE', 'EN_ATENCION', 'ESCALADO', 'RESUELTO'];
  protected readonly nombreNivel = NOMBRE_NIVEL;
  protected readonly nombreEstado = NOMBRE_ESTADO_TICKET;

  protected readonly tickets = signal<TicketResumen[] | null>(null);
  protected readonly error = signal<string | null>(null);
  protected readonly nivel = signal<NivelSoporte | null>(null);
  protected readonly estado = signal<EstadoTicket | null>(null);
  /** "Nivel 2", del detalle del rol en la barra superior. */
  protected readonly miNivel = computed(() => this.sesion.actual()?.detalleRol ?? null);

  protected readonly filtrados = computed(() => (this.tickets() ?? [])
    .filter((t) => this.nivel() === null || t.nivelActual === this.nivel())
    .filter((t) => this.estado() === null || t.estado === this.estado()));

  ngOnInit(): void {
    this.api.listarTickets().subscribe({
      next: (lista) => this.tickets.set(lista),
      error: (e) => this.error.set(leerError(e).mensaje),
    });
  }

  protected elegirEstado(evento: Event): void {
    const valor = (evento.target as HTMLSelectElement).value;
    this.estado.set(valor ? (valor as EstadoTicket) : null);
  }
}
