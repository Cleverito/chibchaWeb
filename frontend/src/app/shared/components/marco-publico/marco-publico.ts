import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';

import { BarraSuperior } from '../barra-superior/barra-superior';

/** Marco de las pantallas sin sesión (inicio de sesión, recuperar contraseña): solo el logo. */
@Component({
  selector: 'app-marco-publico',
  imports: [BarraSuperior, RouterOutlet],
  template: `
    <app-barra-superior [soloLogo]="true" />
    <main class="fondo"><router-outlet /></main>
  `,
  styles: `
    .fondo {
      min-height: calc(100vh - var(--alto-barra));
      background: var(--fondo-suave);
    }
  `,
})
export class MarcoPublico {}
