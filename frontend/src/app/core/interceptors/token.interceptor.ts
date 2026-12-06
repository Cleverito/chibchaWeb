import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';

import { environment } from '../../../environments/environment';
import { SesionService } from '../services/sesion.service';

/**
 * Agrega el token JWT a cada petición hacia la API y cierra la sesión
 * si el backend responde 401 (token vencido o usuario suspendido).
 */
export const tokenInterceptor: HttpInterceptorFn = (peticion, siguiente) => {
  const sesion = inject(SesionService);
  const token = sesion.obtenerToken();

  const haciaApi = peticion.url.startsWith(environment.apiUrl);
  const conToken = token && haciaApi
    ? peticion.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
    : peticion;

  return siguiente(conToken).pipe(
    catchError((error: HttpErrorResponse) => {
      if (error.status === 401 && haciaApi) {
        sesion.cerrarSesion();
      }
      return throwError(() => error);
    }),
  );
};
