import { Component, inject } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

/**
 * Pantalla provisional para las rutas cuyos casos de uso aún no se han
 * implementado. Cada paso del plan la reemplaza por la pantalla real.
 */
@Component({
  selector: 'app-en-construccion',
  template: `
    <div class="contenido">
      <h1 class="titulo-pagina">{{ titulo }}</h1>
      <p class="subtitulo-pagina">Esta sección se implementa en un paso posterior.</p>
      <div class="vacio" style="margin-top: 28px">En construcción</div>
    </div>
  `,
})
export class EnConstruccion {
  protected readonly titulo: string = inject(ActivatedRoute).snapshot.title ?? 'ChibchaWeb';
}
