import { Component, OnInit, inject, input, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';

import { leerError } from '../../../../core/modelos/error-respuesta';
import { Icono } from '../../../../shared/components/icono/icono';
import { fechaHoraLarga, fechaLarga } from '../../../../shared/util/formato';
import { NOMBRE_ESTADO_SOLICITUD, NOMBRE_TRAMITE, SolicitudDetalle } from '../../modelos/solicitud';
import { SolicitudDominioApiService } from '../../services/solicitud-dominio-api.service';
import { OpcionDominioFila } from '../comun/opcion-dominio';

/**
 * DOM-04 Consultar solicitud particular (figura 41). Si está pendiente
 * ofrece "Atender solicitud"; si ya se atendió muestra quién la atendió, el
 * motivo del rechazo o el XML enviado.
 */
@Component({
  selector: 'app-detalle-solicitud',
  imports: [Icono, OpcionDominioFila, RouterLink],
  template: `
    <div class="contenido contenido--angosto">
      <a class="volver" [routerLink]="['/empleado/dominios']" [queryParams]="volverA()">
        <app-icono nombre="atras" [tamano]="16" /> Solicitudes de dominio
      </a>
      @if (error(); as mensaje) {
        <div class="vacio">{{ mensaje }}</div>
      } @else if (solicitud(); as s) {
        <header class="encabezado-pagina">
          <div>
            <h1 class="titulo-pagina">Solicitud {{ s.numero }}</h1>
            <p class="subtitulo-pagina">
              {{ s.tipo === 'REGISTRO' ? 'Solicitud de registro de dominio' : 'Solicitud de transferencia de dominio' }}
            </p>
          </div>
          <span class="insignia insignia--chica" [class.insignia--tenue]="s.estado === 'PENDIENTE'"
                [class.insignia--contorno]="s.estado === 'RECHAZADA'">{{ estado[s.estado] }}</span>
        </header>

        @if (s.tipo === 'REGISTRO') {
          <section class="tarjeta">
            <span class="rotulo">Opciones de dominio solicitadas</span>
            @for (o of s.opciones; track o.idOpcion) {
              <app-opcion-dominio [opcion]="o" />
            }
          </section>
        } @else {
          <section class="tarjeta">
            <span class="rotulo">Dominio a transferir</span>
            <dl class="lista-datos">
              <div class="dato"><dt>Dominio</dt><dd>{{ s.nombreDominio }}</dd></div>
              <div class="dato"><dt>Código de autorización</dt><dd>{{ s.codigoAutorizacion }}</dd></div>
            </dl>
          </section>
        }

        <section class="tarjeta">
          <span class="rotulo">Datos del solicitante</span>
          <dl class="lista-datos">
            <div class="dato"><dt>Cliente</dt><dd>{{ s.nombreSolicitante }}</dd></div>
            <div class="dato"><dt>Correo de contacto</dt><dd>{{ s.correoSolicitante }}</dd></div>
            <div class="dato"><dt>Fecha de solicitud</dt><dd>{{ fechaLarga(s.fechaSolicitud) }}</dd></div>
            <div class="dato"><dt>Tipo</dt><dd>{{ tramite[s.tipo] }}</dd></div>
          </dl>
        </section>

        @if (s.estado !== 'PENDIENTE') {
          <section class="tarjeta">
            <span class="rotulo">Atención</span>
            <dl class="lista-datos">
              <div class="dato"><dt>Atendida por</dt><dd>{{ s.atendidaPor }}</dd></div>
              <div class="dato"><dt>Fecha de atención</dt><dd>{{ fechaHora(s.fechaAtencion) }}</dd></div>
              @if (s.estado === 'ENVIADA') {
                <div class="dato"><dt>Dominio enviado</dt><dd>{{ s.dominioEnviado }}</dd></div>
              } @else {
                <div class="dato campo--completo"><dt>Motivo del rechazo</dt><dd>{{ s.motivoRechazo }}</dd></div>
              }
            </dl>
          </section>
          @if (s.xmlGenerado) {
            <section class="tarjeta">
              <span class="rotulo">XML generado</span>
              <pre class="xml">{{ s.xmlGenerado }}</pre>
            </section>
          }
        } @else {
          <div class="acciones">
            <button type="button" class="btn" (click)="atender(s.idSolicitud)">Atender solicitud</button>
          </div>
        }
      }
    </div>
  `,
  styles: `
    .encabezado-pagina .insignia { margin-top: 6px; }
    .lista-datos .campo--completo { grid-column: 1 / -1; }
    .lista-datos .campo--completo dd { font-weight: 500; }
  `,
})
export class DetalleSolicitud implements OnInit {
  private readonly api = inject(SolicitudDominioApiService);
  private readonly router = inject(Router);

  readonly id = input.required<string>();

  protected readonly solicitud = signal<SolicitudDetalle | null>(null);
  protected readonly error = signal<string | null>(null);

  protected readonly tramite = NOMBRE_TRAMITE;
  protected readonly estado = NOMBRE_ESTADO_SOLICITUD;
  protected readonly fechaLarga = fechaLarga;
  protected readonly fechaHora = fechaHoraLarga;

  ngOnInit(): void {
    this.cargarDetalle(Number(this.id()));
  }

  private cargarDetalle(idSolicitud: number): void {
    this.api.consultarSolicitud(idSolicitud).subscribe({
      next: (s) => this.solicitud.set(s),
      error: (e) => this.error.set(leerError(e).mensaje),
    });
  }

  /** Vuelve a la pestaña del estado de la solicitud. */
  protected volverA(): Record<string, string> {
    const estado = this.solicitud()?.estado;
    return estado && estado !== 'PENDIENTE' ? { estado } : {};
  }

  protected atender(idSolicitud: number): void {
    this.router.navigate(['/empleado/dominios', idSolicitud, 'atender']);
  }
}
