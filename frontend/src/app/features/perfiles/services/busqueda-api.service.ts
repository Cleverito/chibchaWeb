import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../../environments/environment';
import { PerfilDetalle, PerfilResumen, TipoPerfil } from '../modelos/perfil';

/** Llamadas a /api/busquedas del empleado (CONS-01 a CONS-04). Solo lectura. */
@Injectable({ providedIn: 'root' })
export class BusquedaApiService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/busquedas`;

  buscarPerfiles(tipo: TipoPerfil, criterio: string): Observable<PerfilResumen[]> {
    const params = new HttpParams().set('tipo', tipo).set('criterio', criterio.trim());
    return this.http.get<PerfilResumen[]>(this.url, { params });
  }

  consultarDetalle(idPerfil: number): Observable<PerfilDetalle> {
    return this.http.get<PerfilDetalle>(`${this.url}/${idPerfil}`);
  }
}
