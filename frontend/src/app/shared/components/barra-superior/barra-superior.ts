import { Component, computed, inject, input } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';

import { NOMBRE_ROL } from '../../../core/modelos/rol-usuario';
import { MENU_POR_ROL } from '../../../core/navegacion/menu-por-rol';
import { SesionService } from '../../../core/services/sesion.service';

/**
 * Barra superior negra de todas las pantallas: logo, menú del rol,
 * usuario y "Cerrar sesión". Con soloLogo = true (pantallas públicas)
 * muestra únicamente el logo, como en el mockup de inicio de sesión.
 */
@Component({
  selector: 'app-barra-superior',
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './barra-superior.html',
  styleUrl: './barra-superior.css',
})
export class BarraSuperior {
  readonly soloLogo = input(false);
  /** Usuario y Cerrar sesión, sin el menú (cliente que aún no completa su perfil). */
  readonly sinMenu = input(false);

  private readonly sesion = inject(SesionService);
  protected readonly usuario = this.sesion.actual;

  protected readonly menu = computed(() => {
    const actual = this.usuario();
    return actual ? MENU_POR_ROL[actual.rol] : [];
  });

  protected readonly rolTexto = computed(() => {
    const actual = this.usuario();
    if (!actual) return '';
    const rol = NOMBRE_ROL[actual.rol];
    return actual.detalleRol ? `${rol} · ${actual.detalleRol}` : rol;
  });

  protected readonly iniciales = computed(() => {
    const nombre = this.usuario()?.nombreMostrado ?? '';
    return nombre
      .split(/\s+/)
      .filter((parte) => parte.length > 0)
      .slice(0, 2)
      .map((parte) => parte[0].toUpperCase())
      .join('');
  });

  protected cerrarSesion(): void {
    this.sesion.cerrarSesion();
  }
}
