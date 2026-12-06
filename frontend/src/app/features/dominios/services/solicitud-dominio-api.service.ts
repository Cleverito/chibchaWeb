import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../../environments/environment';
import { EstadoSolicitud, ResumenSolicitudes, SolicitudDetalle, SolicitudResumen } from '../modelos/solicitud';

/**
 * Llamadas del módulo de dominios. El cliente usa /mis-dominios (su perfil
 * sale del token) y el empleado /solicitudes-dominio.
 */
@Injectable({ providedIn: 'root' })
export class SolicitudDominioApiService {
  private readonly http = inject(HttpClient);
  private readonly urlCliente = `${environment.apiUrl}/mis-dominios`;
  private readonly url = `${environment.apiUrl}/solicitudes-dominio`;

  solicitarRegistro(opciones: string[]): Observable<SolicitudDetalle> {
    return this.http.post<SolicitudDetalle>(`${this.urlCliente}/registro`, { opciones });
  }

  solicitarTransferencia(nombreDominio: string, codigoAutorizacion: string): Observable<SolicitudDetalle> {
    return this.http.post<SolicitudDetalle>(`${this.urlCliente}/transferencia`, { nombreDominio, codigoAutorizacion });
  }

  listarSolicitudes(estado: EstadoSolicitud | null): Observable<SolicitudResumen[]> {
    const params = estado ? new HttpParams().set('estado', estado) : undefined;
    return this.http.get<SolicitudResumen[]>(this.url, { params });
  }

  resumen(): Observable<ResumenSolicitudes> {
    return this.http.get<ResumenSolicitudes>(`${this.url}/resumen`);
  }

  consultarSolicitud(idSolicitud: number): Observable<SolicitudDetalle> {
    return this.http.get<SolicitudDetalle>(`${this.url}/${idSolicitud}`);
  }

  verificarOpcion(idSolicitud: number, idOpcion: number, disponible: boolean): Observable<SolicitudDetalle> {
    return this.http.post<SolicitudDetalle>(`${this.url}/${idSolicitud}/opciones/${idOpcion}/verificacion`, { disponible });
  }

  enviarSolicitud(idSolicitud: number): Observable<SolicitudDetalle> {
    return this.http.post<SolicitudDetalle>(`${this.url}/${idSolicitud}/enviar`, null);
  }

  rechazarSolicitud(idSolicitud: number, motivo: string): Observable<SolicitudDetalle> {
    return this.http.post<SolicitudDetalle>(`${this.url}/${idSolicitud}/rechazar`, { motivo });
  }
}
