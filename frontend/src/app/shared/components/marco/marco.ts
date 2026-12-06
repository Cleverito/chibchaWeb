import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';

import { BarraSuperior } from '../barra-superior/barra-superior';

/** Marco de las pantallas con sesión: barra superior con el menú del rol + contenido. */
@Component({
  selector: 'app-marco',
  imports: [BarraSuperior, RouterOutlet],
  template: `
    <app-barra-superior />
    <main><router-outlet /></main>
  `,
})
export class Marco {}

/** Marco con la barra sin menú: lo usa "Completa tu perfil" del cliente. */
@Component({
  selector: 'app-marco-sin-menu',
  imports: [BarraSuperior, RouterOutlet],
  template: `
    <app-barra-superior [sinMenu]="true" />
    <main><router-outlet /></main>
  `,
})
export class MarcoSinMenu {}
