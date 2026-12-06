import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';

import { leerError } from '../../../../core/modelos/error-respuesta';
import { SesionService } from '../../../../core/services/sesion.service';
import { Icono } from '../../../../shared/components/icono/icono';
import { fechaLarga, numero } from '../../../../shared/util/formato';
import { NOMBRE_PERIODICIDAD, NOMBRE_PLAN, NOMBRE_PLATAFORMA, PerfilDetalle } from '../../modelos/perfil';
import { MiPerfilApiService } from '../../services/mi-perfil-api.service';
import { NOMBRE_ESTADO_TICKET, NOMBRE_NIVEL, Ticket } from '../../../soporte/modelos/ticket';
import { TicketApiService } from '../../../soporte/services/ticket-api.service';

/**
 * Panel principal del cliente (figura 10). Si el perfil aún no está
 * completo, lleva a "Completa tu perfil". La tarjeta de tickets cuenta los
 * que no están resueltos y muestra el más reciente.
 */
@Component({
  selector: 'app-panel-cliente',
  imports: [Icono, RouterLink],
  template: `
    <div class="contenido">
      <header class="encabezado-pagina">
        <div>
          <h1 class="titulo-pagina">Hola, {{ nombre() }}</h1>
          <p class="subtitulo-pagina">Este es el resumen de tus servicios en ChibchaWeb.</p>
        </div>
      </header>

      @if (error(); as mensaje) {
        <div class="vacio">{{ mensaje }}</div>
      } @else if (perfil(); as p) {
        <section class="grilla-3">
          <article class="tarjeta cifra">
            <span class="rotulo">Próximo pago</span>
            @if (p.cliente?.precio) {
              <p class="dato-grande">\${{ numero(p.cliente!.precio!) }}<span class="dato-unidad">COP</span></p>
              <p class="dato-pie">Vence el {{ fecha(p.cliente?.fechaProximoVencimiento ?? null) }}</p>
            } @else {
              <p class="dato-grande">—</p>
              <p class="dato-pie">Sin plan de hosting asignado</p>
            }
          </article>
          <article class="tarjeta cifra">
            <span class="rotulo">Plan de hosting</span>
            @if (p.cliente?.plan; as plan) {
              <p class="dato-grande">{{ nombrePlan[plan] }}</p>
              <p class="dato-pie">Periodicidad {{ periodicidad[p.cliente!.periodicidad!].toLowerCase() }}</p>
            } @else {
              <p class="dato-grande">Sin asignar</p>
              <p class="dato-pie">Lo asigna el gestor de perfiles</p>
            }
          </article>
          <article class="tarjeta cifra">
            <span class="rotulo">Tickets de soporte</span>
            <p class="dato-grande">{{ abiertos().length }} {{ abiertos().length === 1 ? 'abierto' : 'abiertos' }}</p>
            <p class="dato-pie">
              @if (abiertos()[0]; as t) {
                #{{ t.numero }} · {{ estadoTicket[t.estado] }} · {{ nivelTicket[t.nivelActual] }}
              } @else {
                No tienes tickets en curso
              }
            </p>
          </article>
        </section>

        <span class="rotulo">Sitios web</span>
        <table class="tabla">
          <thead>
            <tr><th style="width: 42%">Dominio</th><th style="width: 33%">Plataforma</th><th>Estado</th></tr>
          </thead>
          <tbody>
            @for (s of p.cliente?.sitios ?? []; track s.idSitio) {
              <tr>
                <td class="destacado">{{ s.nombreDominio }}</td>
                <td>{{ plataforma[s.plataforma] }}</td>
                <td><span class="insignia" [class.insignia--contorno]="s.estado !== 'ACTIVO'">{{ s.estado === 'ACTIVO' ? 'Activo' : 'Inactivo' }}</span></td>
              </tr>
            } @empty {
              <tr><td colspan="3" class="texto-suave">No tienes sitios web registrados.</td></tr>
            }
          </tbody>
        </table>

        <span class="rotulo">Accesos rápidos</span>
        <section class="grilla-2">
          <a class="acceso" routerLink="/cliente/pagos">
            <span class="icono-caja"><app-icono nombre="tarjeta" /></span>
            <span class="texto-acceso"><strong>Realizar pago</strong><span>Paga el monto de tu plan de hosting</span></span>
          </a>
          <a class="acceso" routerLink="/cliente/dominios">
            <span class="icono-caja"><app-icono nombre="globo" /></span>
            <span class="texto-acceso"><strong>Solicitar registro de dominio</strong><span>Propón hasta tres opciones de nombre</span></span>
          </a>
          <a class="acceso" routerLink="/cliente/dominios/transferencia">
            <span class="icono-caja"><app-icono nombre="flechas" /></span>
            <span class="texto-acceso"><strong>Solicitar transferencia de dominio</strong><span>Trae a ChibchaWeb un dominio que ya tienes</span></span>
          </a>
          <a class="acceso" routerLink="/cliente/soporte">
            <span class="icono-caja"><app-icono nombre="soporte" /></span>
            <span class="texto-acceso"><strong>Registrar ticket</strong><span>Reporta un problema con tu sitio web</span></span>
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
export class PanelCliente implements OnInit {
  private readonly api = inject(MiPerfilApiService);
  private readonly sesion = inject(SesionService);
  private readonly router = inject(Router);
  private readonly ticketsApi = inject(TicketApiService);

  protected readonly nombre = computed(() => this.sesion.actual()?.nombreMostrado.split(' ')[0] ?? '');
  protected readonly perfil = signal<PerfilDetalle | null>(null);
  protected readonly error = signal<string | null>(null);
  protected readonly numero = numero;
  protected readonly fecha = fechaLarga;
  protected readonly nombrePlan = NOMBRE_PLAN;
  protected readonly periodicidad = NOMBRE_PERIODICIDAD;
  protected readonly plataforma = NOMBRE_PLATAFORMA;
  protected readonly estadoTicket = NOMBRE_ESTADO_TICKET;
  protected readonly nivelTicket = NOMBRE_NIVEL;
  /** Tickets sin resolver, del más reciente al más antiguo. */
  protected readonly abiertos = signal<Ticket[]>([]);

  ngOnInit(): void {
    this.api.consultarPerfil().subscribe({
      next: (perfil) => {
        if (perfil.estado === 'PENDIENTE_COMPLETAR') {
          this.router.navigateByUrl('/cliente/completar-perfil');
        } else {
          this.perfil.set(perfil);
          this.ticketsApi.listarTicketsCliente().subscribe({
            next: (lista) => this.abiertos.set(lista.filter((t) => t.estado !== 'RESUELTO')),
            error: () => {},
          });
        }
      },
      error: (error) => this.error.set(leerError(error).mensaje),
    });
  }
}
