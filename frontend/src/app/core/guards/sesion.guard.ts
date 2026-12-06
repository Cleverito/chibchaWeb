import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import { RolUsuario } from '../modelos/rol-usuario';
import { SesionService } from '../services/sesion.service';
import { rutaInicio } from '../navegacion/menu-por-rol';

/**
 * SesionGuard del diseño: "verificar si la sesión del usuario está activa"
 * y "verificar si tiene permisos". Cada ruta declara en data.roles qué roles
 * pueden entrar.
 *  - Sin sesión: lleva a iniciar sesión.
 *  - Con sesión pero sin el rol: lleva al inicio de su propio rol.
 */
export const sesionGuard: CanActivateFn = (ruta) => {
  const sesion = inject(SesionService);
  const router = inject(Router);

  const rol = sesion.obtenerRol();
  if (!sesion.obtenerToken() || !rol) {
    return router.createUrlTree(['/iniciar-sesion'], { queryParams: { sesion: 'expirada' } });
  }

  const permitidos = ruta.data?.['roles'] as RolUsuario[] | undefined;
  if (permitidos && !permitidos.includes(rol)) {
    return router.createUrlTree([rutaInicio(rol)]);
  }
  return true;
};
