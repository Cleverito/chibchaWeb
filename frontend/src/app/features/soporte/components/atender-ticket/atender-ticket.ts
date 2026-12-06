import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';

import { ErrorRespuesta, leerError } from '../../../../core/modelos/error-respuesta';
import { Icono } from '../../../../shared/components/icono/icono';
import { Modal } from '../../../../shared/components/modal/modal';
import { fechaHora } from '../../../../shared/util/formato';
import { Bloqueado } from '../../../perfiles/components/comun/campo';
import { NOMBRE_NIVEL, Ticket, siguienteNivel } from '../../modelos/ticket';
import { TicketApiService } from '../../services/ticket-api.service';
import { EstadoTicketInsignia, HistorialTicket } from '../comun/historial-ticket';

type Accion = 'resolver' | 'escalar';

/**
 * TICK-05 Atender ticket y TICK-06 Escalar (figuras 73 a 77). Al abrir la
 * pantalla el ticket pasa a "En atención"; el técnico lo resuelve con la
 * solución para el cliente o lo escala con el diagnóstico.
 */
@Component({
  selector: 'app-atender-ticket',
  imports: [Bloqueado, EstadoTicketInsignia, HistorialTicket, Icono, Modal, RouterLink],
  templateUrl: './atender-ticket.html',
})
export class AtenderTicket implements OnInit {
  private readonly api = inject(TicketApiService);
  private readonly router = inject(Router);

  readonly id = input.required<string>();
  /** ?accion=escalar cuando se llega desde "Escalar a siguiente nivel". */
  readonly accion = input<string | null>(null);

  protected readonly ticket = signal<Ticket | null>(null);
  protected readonly error = signal<string | null>(null);
  protected readonly eleccion = signal<Accion>('resolver');
  protected readonly comentario = signal('');
  protected readonly errorComentario = signal<string | null>(null);
  protected readonly guardando = signal(false);
  protected readonly resultado = signal<Ticket | null>(null);
  protected readonly ultimoNivel = signal<string | null>(null);
  protected readonly fallo = signal<ErrorRespuesta | null>(null);

  protected readonly nivel = NOMBRE_NIVEL;
  protected readonly fecha = fechaHora;
  protected readonly siguiente = computed(() => {
    const t = this.ticket();
    const n = t ? siguienteNivel(t.nivelActual) : null;
    return n ? NOMBRE_NIVEL[n] : null;
  });

  ngOnInit(): void {
    if (this.accion() === 'escalar') this.eleccion.set('escalar');
    this.cargarDetalle(Number(this.id()));
  }

  /** "Mostrar interfaz de atención": el backend deja el ticket En atención. */
  private cargarDetalle(idTicket: number): void {
    this.api.atenderTicket(idTicket).subscribe({
      next: (t) => {
        this.ticket.set(t);
        if (this.eleccion() === 'escalar' && !siguienteNivel(t.nivelActual)) {
          this.eleccion.set('resolver');
          this.ultimoNivel.set(NOMBRE_NIVEL[t.nivelActual]);
        }
      },
      error: (e) => {
        const error = leerError(e);
        if (error.codigo === 'NIVEL_NO_ASIGNADO' || error.codigo === 'TICKET_RESUELTO') {
          this.router.navigate(['/soporte/tickets', idTicket], { replaceUrl: true });
        } else {
          this.error.set(error.mensaje);
        }
      },
    });
  }

  protected elegir(accion: Accion): void {
    const t = this.ticket();
    if (accion === 'escalar' && t && !siguienteNivel(t.nivelActual)) {
      this.ultimoNivel.set(NOMBRE_NIVEL[t.nivelActual]);
      return;
    }
    this.eleccion.set(accion);
    this.errorComentario.set(null);
  }

  protected leer(evento: Event): string {
    return (evento.target as HTMLTextAreaElement).value;
  }

  protected guardar(): void {
    const t = this.ticket();
    if (!t || this.guardando()) return;
    const texto = this.comentario().trim();
    if (!texto) {
      this.errorComentario.set(this.eleccion() === 'resolver'
        ? 'Escribe la solución para el cliente.' : 'Escribe el diagnóstico y el motivo del escalamiento.');
      return;
    }
    this.guardando.set(true);
    const peticion = this.eleccion() === 'resolver'
      ? this.api.resolverTicket(t.idTicket, texto) : this.api.escalarTicket(t.idTicket, texto);
    peticion.subscribe({
      next: (r) => {
        this.guardando.set(false);
        this.resultado.set(r);
      },
      error: (e) => {
        this.guardando.set(false);
        const error = leerError(e);
        if (error.codigo === 'ULTIMO_NIVEL') this.ultimoNivel.set(NOMBRE_NIVEL[t.nivelActual]);
        else this.fallo.set(error);
      },
    });
  }

  /** Errores del servidor o sin conexión: "No fue posible guardar el ticket" (figura 77). */
  protected esFalloTecnico(e: ErrorRespuesta): boolean {
    return e.estado === 0 || e.estado >= 500;
  }

  protected cancelar(): void {
    const t = this.ticket();
    this.router.navigate(t ? ['/soporte/tickets', t.idTicket] : ['/soporte/tickets']);
  }

  protected irALista(): void {
    this.router.navigateByUrl('/soporte/tickets');
  }
}
