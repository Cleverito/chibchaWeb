import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';

import { RolUsuario } from '../modelos/rol-usuario';
import { Sesion } from '../modelos/sesion';

const CLAVE = 'chibchaweb.sesion';

/**
 * Guarda la sesión del usuario (token JWT, rol y nombre) mientras la
 * pestaña esté abierta. La usan el guard de rutas, el interceptor que
 * agrega el token y la barra superior.
 */
@Injectable({ providedIn: 'root' })
export class SesionService {
  private readonly router = inject(Router);
  private readonly sesion = signal<Sesion | null>(this.leer());

  readonly actual = this.sesion.asReadonly();
  readonly activa = computed(() => this.sesion() !== null);

  guardarSesion(sesion: Sesion): void {
    sessionStorage.setItem(CLAVE, JSON.stringify(sesion));
    this.sesion.set(sesion);
  }

  obtenerToken(): string | null {
    return this.sesion()?.token ?? null;
  }

  obtenerRol(): RolUsuario | null {
    return this.sesion()?.rol ?? null;
  }

  cerrarSesion(): void {
    sessionStorage.removeItem(CLAVE);
    this.sesion.set(null);
    this.router.navigateByUrl('/iniciar-sesion');
  }

  private leer(): Sesion | null {
    try {
      const guardada = sessionStorage.getItem(CLAVE);
      return guardada ? (JSON.parse(guardada) as Sesion) : null;
    } catch {
      return null;
    }
  }
}
