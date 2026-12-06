import { Component, OnInit, inject, input, signal } from '@angular/core';
import { Location } from '@angular/common';
import { RouterLink } from '@angular/router';

import { leerError } from '../../../../core/modelos/error-respuesta';
import { fechaCorta } from '../../../../shared/util/formato';
import {
  EstadoSolicitud,
  NOMBRE_ESTADO_SOLICITUD,
  NOMBRE_TRAMITE,
  SolicitudResumen,
} from '../../modelos/solicitud';
import { SolicitudDominioApiService } from '../../services/solicitud-dominio-api.service';

const PESTANAS: { estado: EstadoSolicitud; nombre: string; vacio: string }[] = [
  { estado: 'PENDIENTE', nombre: 'Pendientes', vacio: 'No hay solicitudes pendientes por atender.' },
  { estado: 'ENVIADA', nombre: 'Enviadas', vacio: 'Aún no se ha enviado ninguna solicitud al registrador.' },
  { estado: 'RECHAZADA', nombre: 'Rechazadas', vacio: 'No hay solicitudes rechazadas.' },
];

/** DOM-03 Visualizar solicitudes de dominio (figura 40), separadas por estado. */
@Component({
  selector: 'app-solicitudes-dominio',
  imports: [RouterLink],
  template: `
    <div class="contenido">
      <header class="encabezado-pagina">
        <div>
          <h1 class="titulo-pagina">Solicitudes de dominio</h1>
          <p class="subtitulo-pagina">Solicitudes de registro y transferencia recibidas.</p>
        </div>
      </header>

      <div class="pestanas" role="tablist" aria-label="Estado de la solicitud">
        @for (p of pestanas; track p.estado) {
          <button type="button" role="tab" [class.activa]="p.estado === actual()" [attr.aria-selected]="p.estado === actual()"
                  (click)="seleccionar(p.estado)">
            {{ p.nombre }}@if (p.estado === 'PENDIENTE' && pendientes() !== null) { ({{ pendientes() }}) }
          </button>
        }
      </div>

      @if (error(); as mensaje) {
        <div class="vacio">{{ mensaje }}</div>
      } @else if (solicitudes(); as lista) {
        @if (lista.length === 0) {
          <div class="vacio">{{ vacio() }}</div>
        } @else {
          <table class="tabla">
            <thead>
              <tr>
                <th>Solicitud</th><th>Tipo</th><th>Dominio(s)</th><th>Cliente</th><th>Fecha</th><th>Estado</th>
                <th><span class="oculto-visual">Acciones</span></th>
              </tr>
            </thead>
            <tbody>
              @for (s of lista; track s.idSolicitud) {
                <tr>
                  <td class="destacado">{{ s.numero }}</td>
                  <td>{{ tramite[s.tipo] }}</td>
                  <td>{{ s.dominio }}@if (s.opcionesAdicionales > 0) { (+{{ s.opcionesAdicionales }}) }</td>
                  <td>{{ s.nombreSolicitante }}</td>
                  <td class="fecha">{{ fechaCorta(s.fechaSolicitud) }}</td>
                  <td>
                    <span class="insignia insignia--chica" [class.insignia--tenue]="s.estado === 'PENDIENTE'"
                          [class.insignia--contorno]="s.estado === 'RECHAZADA'">{{ estadoNombre[s.estado] }}</span>
                  </td>
                  <td class="enlaces ver"><a [routerLink]="['/empleado/dominios', s.idSolicitud]">Ver solicitud</a></td>
                </tr>
              }
            </tbody>
          </table>
        }
      }
    </div>
  `,
  styles: `
    th:nth-child(1) { width: 12%; }
    th:nth-child(2) { width: 14%; }
    th:nth-child(3) { width: 18%; }
    th:nth-child(4) { width: 18.5%; }
    th:nth-child(5) { width: 12.6%; }
    td { padding-left: 20px !important; }
    th { padding-left: 20px !important; }
    .tabla td { height: 63px; }
    .ver { font-size: 15px; }
  `,
})
export class SolicitudesDominio implements OnInit {
  private readonly api = inject(SolicitudDominioApiService);
  private readonly location = inject(Location);

  /** ?estado=ENVIADA para volver a la misma pestaña desde el detalle. */
  readonly estado = input<EstadoSolicitud | null>(null);

  protected readonly pestanas = PESTANAS;
  protected readonly actual = signal<EstadoSolicitud>('PENDIENTE');
  protected readonly solicitudes = signal<SolicitudResumen[] | null>(null);
  protected readonly pendientes = signal<number | null>(null);
  protected readonly error = signal<string | null>(null);

  protected readonly tramite = NOMBRE_TRAMITE;
  protected readonly estadoNombre = NOMBRE_ESTADO_SOLICITUD;
  protected readonly fechaCorta = fechaCorta;

  ngOnInit(): void {
    const inicial = this.estado();
    this.actual.set(inicial && PESTANAS.some((p) => p.estado === inicial) ? inicial : 'PENDIENTE');
    this.desplegarInterfaz();
  }


  private desplegarInterfaz(): void {
    this.api.resumen().subscribe({ next: (r) => this.pendientes.set(r.pendientes), error: () => {} });
    this.cargar();
  }

  private cargar(): void {
    this.solicitudes.set(null);
    this.error.set(null);
    this.api.listarSolicitudes(this.actual()).subscribe({
      next: (lista) => {
        this.solicitudes.set(lista);
        if (this.actual() === 'PENDIENTE') this.pendientes.set(lista.length);
      },
      error: (e) => this.error.set(leerError(e).mensaje),
    });
  }

  protected seleccionar(estado: EstadoSolicitud): void {
    if (estado === this.actual()) return;
    this.actual.set(estado);
    this.location.replaceState('/empleado/dominios', estado === 'PENDIENTE' ? '' : `estado=${estado}`);
    this.cargar();
  }

  protected vacio(): string {
    return PESTANAS.find((p) => p.estado === this.actual())!.vacio;
  }
}
