import { Routes } from '@angular/router';

import { RolUsuario } from './core/modelos/rol-usuario';
import { sesionGuard } from './core/guards/sesion.guard';
import { Marco } from './shared/components/marco/marco';
import { MarcoPublico } from './shared/components/marco-publico/marco-publico';
import { EnConstruccion } from './shared/components/en-construccion/en-construccion';

/** Rutas de un rol: todas pasan por el guard y solo admiten ese rol. */
function rutasDeRol(prefijo: string, roles: RolUsuario[], paginas: [string, string][]): Routes {
  return [
    {
      path: prefijo,
      component: Marco,
      canActivate: [sesionGuard],
      data: { roles },
      children: [
        ...paginas.map(([path, title]) => ({ path, title, component: EnConstruccion })),
        { path: '', pathMatch: 'full' as const, redirectTo: paginas[0][0] },
      ],
    },
  ];
}

/*
 * Paso 0: todas las pantallas usan EnConstruccion. Cada paso del plan
 * reemplaza el componente de sus rutas por la pantalla real.
 */
export const routes: Routes = [
  {
    path: '',
    component: MarcoPublico,
    children: [
      { path: 'iniciar-sesion', title: 'Iniciar sesión', component: EnConstruccion },
      { path: 'recuperar-contrasena', title: 'Recuperar contraseña', component: EnConstruccion },
      { path: '', pathMatch: 'full', redirectTo: 'iniciar-sesion' },
    ],
  },
  ...rutasDeRol('cliente', ['CLIENTE'], [
    ['inicio', 'Inicio'],
    ['perfil', 'Mi perfil'],
    ['pagos', 'Pagos'],
    ['dominios', 'Dominios'],
    ['soporte', 'Soporte'],
  ]),
  ...rutasDeRol('distribuidor', ['DISTRIBUIDOR'], [
    ['inicio', 'Inicio'],
    ['pagos', 'Pagos'],
  ]),
  ...rutasDeRol('empleado', ['EMPLEADO'], [
    ['inicio', 'Inicio'],
    ['busquedas', 'Búsquedas'],
    ['dominios', 'Gestión de dominios'],
    ['comisiones', 'Comisiones'],
  ]),
  ...rutasDeRol('gestor', ['GESTOR_PERFILES'], [
    ['inicio', 'Inicio'],
    ['perfiles', 'Gestión de perfiles de negocio'],
  ]),
  ...rutasDeRol('soporte', ['SOPORTE_TECNICO'], [
    ['inicio', 'Inicio'],
    ['tickets', 'Tickets'],
  ]),
  ...rutasDeRol('admin', ['ADMIN_SISTEMA'], [
    ['inicio', 'Inicio'],
    ['usuarios', 'Gestión de usuarios'],
  ]),
  { path: '**', redirectTo: '' },
];
