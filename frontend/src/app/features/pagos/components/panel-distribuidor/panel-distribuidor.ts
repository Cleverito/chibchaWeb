import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { leerError } from '../../../../core/modelos/error-respuesta';
import { SesionService } from '../../../../core/services/sesion.service';
import { Icono } from '../../../../shared/components/icono/icono';
import { numero } from '../../../../shared/util/formato';
import { NOMBRE_CATEGORIA, UMBRAL_PREMIUM } from '../../../perfiles/modelos/perfil';
import { Monto } from '../../modelos/pago';
import { PagoApiService } from '../../services/pago-api.service';

/** Panel principal del distribuidor (figura 26). */
@Component({
  selector: 'app-panel-distribuidor',
  imports: [Icono, RouterLink],
  template: `
    <div class="contenido">
      <header class="encabezado-pagina">
        <div>
          <h1 class="titulo-pagina">Hola, {{ nombre() }}</h1>
          <p class="subtitulo-pagina">Resumen de tu actividad como distribuidor de ChibchaWeb.</p>
        </div>
      </header>

      @if (error(); as mensaje) {
        <div class="vacio">{{ mensaje }}</div>
      } @else if (monto(); as m) {
        <section class="grilla-3">
          <article class="tarjeta cifra">
            <span class="rotulo">Monto pendiente</span>
            <p class="dato-grande">\${{ numero(m.monto) }}<span class="dato-unidad">{{ m.moneda }}</span></p>
            <p class="dato-pie">{{ m.cantidadDominios }} dominios tramitados sin facturar</p>
          </article>
          <article class="tarjeta cifra">
            <span class="rotulo">Categoría</span>
            <p class="dato-grande">{{ categoria[m.categoria!] }}</p>
            <p class="dato-pie">
              Comisión del {{ m.porcentajeComision }} %
              @if (m.categoria === 'BASICO') { · Premium desde {{ umbral + 1 }} dominios }
            </p>
          </article>
          <article class="tarjeta cifra">
            <span class="rotulo">Dominios tramitados</span>
            <p class="dato-grande">{{ numero(m.totalDominios ?? 0) }}</p>
            <p class="dato-pie">Total acumulado en ChibchaWeb</p>
          </article>
        </section>
      }

      <span class="rotulo">Accesos rápidos</span>
      <section class="grilla-2">
        <a class="acceso" routerLink="/distribuidor/pagos">
          <span class="icono-caja"><app-icono nombre="tarjeta" /></span>
          <span class="texto-acceso"><strong>Pagar dominios tramitados</strong><span>Consulta el monto pendiente y realiza el pago</span></span>
        </a>
      </section>
    </div>
  `,
  styles: `
    .cifra { min-height: 147px; }
    .acceso { min-height: 89px; }
  `,
})
export class PanelDistribuidor implements OnInit {
  private readonly api = inject(PagoApiService);
  private readonly sesion = inject(SesionService);

  /** "Redes Andinas S.A.S." → "Redes Andinas" */
  protected readonly nombre = computed(() =>
    (this.sesion.actual()?.nombreMostrado ?? '').replace(/\s+(S\.?A\.?S\.?|Ltda\.?|S\.?A\.?)$/i, ''));
  protected readonly monto = signal<Monto | null>(null);
  protected readonly error = signal<string | null>(null);
  protected readonly numero = numero;
  protected readonly categoria = NOMBRE_CATEGORIA;
  protected readonly umbral = UMBRAL_PREMIUM;

  ngOnInit(): void {
    this.api.consultarMontoDominios().subscribe({
      next: (monto) => this.monto.set(monto),
      error: (error) => this.error.set(leerError(error).mensaje),
    });
  }
}
