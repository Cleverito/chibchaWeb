import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { leerError } from '../../../../core/modelos/error-respuesta';
import { SesionService } from '../../../../core/services/sesion.service';
import { Icono } from '../../../../shared/components/icono/icono';
import { NIVELES, NOMBRE_NIVEL, ResumenTickets } from '../../modelos/ticket';
import { TicketApiService } from '../../services/ticket-api.service';
import { TablaTickets } from '../comun/tabla-tickets';

/** Panel principal del técnico de soporte (figura 69). */
@Component({
  selector: 'app-panel-soporte',
  imports: [Icono, RouterLink, TablaTickets],
  template: `
    <div class="contenido">
      <header class="encabezado-pagina">
        <div>
          <h1 class="titulo-pagina">Hola, {{ nombre() }}</h1>
          <p class="subtitulo-pagina">Resumen de los tickets de soporte técnico.</p>
        </div>
      </header>

      @if (error(); as mensaje) {
        <div class="vacio">{{ mensaje }}</div>
      } @else if (resumen(); as r) {
        <section class="grilla-3">
          <article class="tarjeta cifra">
            <span class="rotulo">Por atender en tu nivel</span>
            <p class="dato-grande">{{ r.porAtenderEnTuNivel }}</p>
            <p class="dato-pie">{{ r.nivel === 'NIVEL1' ? 'Tickets abiertos en el Nivel 1' : 'Tickets escalados al ' + nivel[r.nivel] }}</p>
          </article>
          <article class="tarjeta cifra">
            <span class="rotulo">Tickets sin resolver</span>
            <p class="dato-grande">{{ r.sinResolver }}</p>
            <p class="dato-pie">{{ porNivel() }}</p>
          </article>
          <article class="tarjeta cifra">
            <span class="rotulo">Resueltos este mes</span>
            <p class="dato-grande">{{ r.resueltosMes }}</p>
            <p class="dato-pie">En todos los niveles de servicio</p>
          </article>
        </section>

        <span class="rotulo">Tickets asignados a tu nivel</span>
        @if (r.asignados.length === 0) {
          <div class="vacio">No hay tickets por atender en el {{ nivel[r.nivel] }}.</div>
        } @else {
          <app-tabla-tickets [tickets]="r.asignados" [resaltar]="false" />
        }

        <span class="rotulo">Accesos rápidos</span>
        <section class="grilla-3">
          <a class="acceso" routerLink="/soporte/tickets">
            <span class="icono-caja"><app-icono nombre="soporte" /></span>
            <span class="texto-acceso"><strong>Tickets</strong><span>Ver, consultar, atender y escalar</span></span>
          </a>
        </section>
      }
    </div>
  `,
  styles: `
    .cifra { min-height: 129px; }
    .acceso { min-height: 89px; }
  `,
})
export class PanelSoporte implements OnInit {
  private readonly api = inject(TicketApiService);
  private readonly sesion = inject(SesionService);

  protected readonly nombre = computed(() => this.sesion.actual()?.nombreMostrado.split(' ')[0] ?? '');
  protected readonly resumen = signal<ResumenTickets | null>(null);
  protected readonly error = signal<string | null>(null);
  protected readonly nivel = NOMBRE_NIVEL;

  ngOnInit(): void {
    this.api.resumen().subscribe({
      next: (r) => this.resumen.set(r),
      error: (e) => this.error.set(leerError(e).mensaje),
    });
  }

  /** "2 en Nivel 1 · 2 en Nivel 2 · 1 en Nivel 3" */
  protected porNivel(): string {
    const r = this.resumen();
    if (!r || r.sinResolver === 0) return 'Todos los tickets están resueltos';
    return NIVELES.map((n) => `${r.sinResolverPorNivel[n] ?? 0} en ${NOMBRE_NIVEL[n]}`).join(' · ');
  }
}
