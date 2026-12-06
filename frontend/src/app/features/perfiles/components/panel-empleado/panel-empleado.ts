import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { SesionService } from '../../../../core/services/sesion.service';
import { Icono } from '../../../../shared/components/icono/icono';
import { ResumenComisiones } from '../../../comisiones/modelos/comision';
import { ComisionApiService } from '../../../comisiones/services/comision-api.service';
import { ResumenSolicitudes } from '../../../dominios/modelos/solicitud';
import { SolicitudDominioApiService } from '../../../dominios/services/solicitud-dominio-api.service';

/**
 * Panel principal del empleado (figura 33). Las cifras de solicitudes de
 * dominio salen de /api/solicitudes-dominio/resumen y la de comisiones de
 * /api/comisiones/resumen (el último mes cerrado).
 */
@Component({
  selector: 'app-panel-empleado',
  imports: [Icono, RouterLink],
  template: `
    <div class="contenido">
      <header class="encabezado-pagina">
        <div>
          <h1 class="titulo-pagina">Hola, {{ nombre() }}</h1>
          <p class="subtitulo-pagina">Resumen de tus tareas en ChibchaWeb.</p>
        </div>
      </header>

      <section class="grilla-3">
        <article class="tarjeta cifra">
          <span class="rotulo">Solicitudes pendientes</span>
          <p class="dato-grande">{{ dominios()?.pendientes ?? 0 }}</p>
          <p class="dato-pie">
            @if (dominios(); as d) {
              @if (d.pendientes > 0) {
                {{ d.pendientesRegistro }} de registro · {{ d.pendientesTransferencia }} de transferencia
              } @else {
                Sin solicitudes de dominio por revisar
              }
            }
          </p>
        </article>
        <article class="tarjeta cifra">
          <span class="rotulo">Comisiones pendientes</span>
          <p class="dato-grande">{{ comisiones()?.distribuidores ?? 0 }} {{ comisiones()?.distribuidores === 1 ? 'distribuidor' : 'distribuidores' }}</p>
          <p class="dato-pie">
            @if (comisiones(); as c) { Periodo: {{ c.nombrePeriodo }} }
          </p>
        </article>
        <article class="tarjeta cifra">
          <span class="rotulo">Solicitudes enviadas</span>
          <p class="dato-grande">{{ dominios()?.enviadasMes ?? 0 }}</p>
          <p class="dato-pie">Al registrador, este mes</p>
        </article>
      </section>

      <span class="rotulo">Accesos rápidos</span>
      <section class="grilla-3">
        <a class="acceso" routerLink="/empleado/busquedas">
          <span class="icono-caja"><app-icono nombre="lupa" /></span>
          <span class="texto-acceso"><strong>Búsquedas</strong><span>Clientes, empleados y distribuidores</span></span>
        </a>
        <a class="acceso" routerLink="/empleado/dominios">
          <span class="icono-caja"><app-icono nombre="globo" /></span>
          <span class="texto-acceso"><strong>Gestión de dominios</strong><span>Revisar y atender solicitudes</span></span>
        </a>
        <a class="acceso" routerLink="/empleado/comisiones">
          <span class="icono-caja"><app-icono nombre="tarjeta" /></span>
          <span class="texto-acceso"><strong>Comisiones</strong><span>Generar cheques del periodo</span></span>
        </a>
      </section>
    </div>
  `,
  styles: `
    .cifra { min-height: 129px; }
    .acceso { min-height: 89px; padding-right: 10px; }
    .texto-acceso span { white-space: nowrap; }
  `,
})
export class PanelEmpleado implements OnInit {
  private readonly sesion = inject(SesionService);
  private readonly solicitudes = inject(SolicitudDominioApiService);
  private readonly comisionesApi = inject(ComisionApiService);
  protected readonly dominios = signal<ResumenSolicitudes | null>(null);
  protected readonly comisiones = signal<ResumenComisiones | null>(null);

  ngOnInit(): void {
    this.solicitudes.resumen().subscribe({ next: (r) => this.dominios.set(r), error: () => {} });
    this.comisionesApi.resumen().subscribe({ next: (r) => this.comisiones.set(r), error: () => {} });
  }

  protected readonly nombre = computed(() => this.sesion.actual()?.nombreMostrado.split(' ')[0] ?? '');
}
