import { Component, computed, inject } from '@angular/core';
import { RouterLink } from '@angular/router';

import { SesionService } from '../../../../core/services/sesion.service';
import { Icono } from '../../../../shared/components/icono/icono';

/**
 * Panel principal del empleado (figura 33). Las cifras de solicitudes de
 * dominio y de comisiones se llenan en los pasos de Dominios y Comisiones.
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
          <p class="dato-grande">0</p>
          <p class="dato-pie">Sin solicitudes de dominio por revisar</p>
        </article>
        <article class="tarjeta cifra">
          <span class="rotulo">Comisiones pendientes</span>
          <p class="dato-grande">0 distribuidores</p>
          <p class="dato-pie">Sin comisiones por pagar</p>
        </article>
        <article class="tarjeta cifra">
          <span class="rotulo">Solicitudes enviadas</span>
          <p class="dato-grande">0</p>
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
export class PanelEmpleado {
  private readonly sesion = inject(SesionService);
  protected readonly nombre = computed(() => this.sesion.actual()?.nombreMostrado.split(' ')[0] ?? '');
}
