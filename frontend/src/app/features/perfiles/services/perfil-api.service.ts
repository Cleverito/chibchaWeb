import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../../environments/environment';
import {
  OrigenBaja,
  PerfilClienteSolicitud,
  PerfilDetalle,
  PerfilDistribuidorSolicitud,
  PerfilEmpleadoSolicitud,
  PerfilInhabilitado,
  PerfilResumen,
  ResumenPerfiles,
  TipoPerfil,
} from '../modelos/perfil';

/** Llamadas a /api/perfiles del gestor de perfiles (GDP-00 a GDP-12). Envían el idPerfil. */
@Injectable({ providedIn: 'root' })
export class PerfilApiService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/perfiles`;

  resumen(): Observable<ResumenPerfiles> {
    return this.http.get<ResumenPerfiles>(`${this.url}/resumen`);
  }

  listarPerfiles(tipo: TipoPerfil, texto = ''): Observable<PerfilResumen[]> {
    let params = new HttpParams().set('tipo', tipo);
    if (texto.trim()) params = params.set('texto', texto.trim());
    return this.http.get<PerfilResumen[]>(this.url, { params });
  }

  consultarPerfil(idPerfil: number): Observable<PerfilDetalle> {
    return this.http.get<PerfilDetalle>(`${this.url}/${idPerfil}`);
  }

  completarPerfilEmpleado(idPerfil: number, solicitud: PerfilEmpleadoSolicitud): Observable<PerfilDetalle> {
    return this.http.post<PerfilDetalle>(`${this.url}/${idPerfil}/empleado`, solicitud);
  }

  modificarPerfilEmpleado(idPerfil: number, solicitud: PerfilEmpleadoSolicitud): Observable<PerfilDetalle> {
    return this.http.put<PerfilDetalle>(`${this.url}/${idPerfil}/empleado`, solicitud);
  }

  completarPerfilDistribuidor(idPerfil: number, solicitud: PerfilDistribuidorSolicitud): Observable<PerfilDetalle> {
    return this.http.post<PerfilDetalle>(`${this.url}/${idPerfil}/distribuidor`, solicitud);
  }

  modificarPerfilDistribuidor(idPerfil: number, solicitud: PerfilDistribuidorSolicitud): Observable<PerfilDetalle> {
    return this.http.put<PerfilDetalle>(`${this.url}/${idPerfil}/distribuidor`, solicitud);
  }

  completarPerfilCliente(idPerfil: number, solicitud: PerfilClienteSolicitud): Observable<PerfilDetalle> {
    return this.http.post<PerfilDetalle>(`${this.url}/${idPerfil}/cliente`, solicitud);
  }

  modificarPerfilCliente(idPerfil: number, solicitud: PerfilClienteSolicitud): Observable<PerfilDetalle> {
    return this.http.put<PerfilDetalle>(`${this.url}/${idPerfil}/cliente`, solicitud);
  }

  inhabilitarPerfil(idPerfil: number, origen: OrigenBaja | null, referencia: string): Observable<PerfilInhabilitado> {
    return this.http.post<PerfilInhabilitado>(`${this.url}/${idPerfil}/inhabilitar`, { origen, referencia });
  }
}
