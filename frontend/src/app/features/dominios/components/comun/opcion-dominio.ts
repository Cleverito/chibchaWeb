import { Component, input } from '@angular/core';

import { OpcionDominio } from '../../modelos/solicitud';

/**
 * Fila de una opción de dominio con su prioridad y el resultado de la
 * verificación (figuras 41, 42 y 44). Los botones de verificación se
 * proyectan en lugar de la insignia.
 */
@Component({
  selector: 'app-opcion-dominio',
  host: {
    class: 'opcion-dominio',
    '[class.elegida]': 'opcion().seleccionada',
    '[class.descartada]': "opcion().estadoVerificacion === 'NO_DISPONIBLE'",
  },
  template: `
    <span class="numero-opcion" [class.relleno]="opcion().seleccionada">{{ opcion().prioridad }}</span>
    <span class="texto-opcion">
      <strong>{{ opcion().nombreDominio }}</strong>
      <small>Prioridad {{ opcion().prioridad }}</small>
    </span>
    <ng-content>
      @switch (opcion().estadoVerificacion) {
        @case ('DISPONIBLE') { <span class="insignia insignia--chica">Disponible — seleccionada</span> }
        @case ('NO_DISPONIBLE') { <span class="insignia insignia--chica insignia--tenue">No disponible — descartada</span> }
        @default { <span class="insignia insignia--chica insignia--punteada">Por verificar</span> }
      }
    </ng-content>
  `,
})
export class OpcionDominioFila {
  readonly opcion = input.required<OpcionDominio>();
}

/** Tarjeta gris "Datos del titular · Tomados de tu perfil" (figuras 22 y 23). */
@Component({
  selector: 'app-datos-titular',
  host: { style: 'display: block; margin-top: 22px' },
  template: `
    <section class="tarjeta tarjeta--suave">
      <div class="cabecera-tarjeta">
        <span class="rotulo">Datos del titular</span>
        <span class="nota-tarjeta">Tomados de tu perfil</span>
      </div>
      <dl class="lista-datos">
        <div class="dato"><dt>Titular</dt><dd>{{ nombre() || '—' }}</dd></div>
        <div class="dato"><dt>Correo de contacto</dt><dd>{{ correo() || '—' }}</dd></div>
      </dl>
    </section>
  `,
})
export class DatosTitular {
  readonly nombre = input<string | null>(null);
  readonly correo = input<string | null>(null);
}
