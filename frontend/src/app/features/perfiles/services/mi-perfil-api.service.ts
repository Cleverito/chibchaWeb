import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../../environments/environment';
import { PerfilClienteSolicitud, PerfilDetalle } from '../modelos/perfil';

/**
 * Llamadas a /api/mi-perfil: el cliente sobre su propio perfil (GDC-01 a 03).
 * No envían idPerfil: el backend lo saca del token.
 */
@Injectable({ providedIn: 'root' })
export class MiPerfilApiService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/mi-perfil`;

  consultarPerfil(): Observable<PerfilDetalle> {
    return this.http.get<PerfilDetalle>(this.url);
  }

  completarPerfil(solicitud: PerfilClienteSolicitud): Observable<PerfilDetalle> {
    return this.http.post<PerfilDetalle>(this.url, solicitud);
  }

  modificarPerfil(solicitud: PerfilClienteSolicitud): Observable<PerfilDetalle> {
    return this.http.put<PerfilDetalle>(this.url, solicitud);
  }
}
