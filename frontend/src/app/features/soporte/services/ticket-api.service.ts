import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../../environments/environment';
import { ResumenTickets, Ticket, TicketResumen } from '../modelos/ticket';

/** Llamadas del módulo de soporte. El cliente usa /mis-tickets y el técnico /tickets. */
@Injectable({ providedIn: 'root' })
export class TicketApiService {
  private readonly http = inject(HttpClient);
  private readonly urlCliente = `${environment.apiUrl}/mis-tickets`;
  private readonly url = `${environment.apiUrl}/tickets`;

  crearTicket(idSitio: number | null, asunto: string, descripcion: string): Observable<Ticket> {
    return this.http.post<Ticket>(this.urlCliente, { idSitio, asunto, descripcion });
  }

  listarTicketsCliente(): Observable<Ticket[]> {
    return this.http.get<Ticket[]>(this.urlCliente);
  }

  listarTickets(): Observable<TicketResumen[]> {
    return this.http.get<TicketResumen[]>(this.url);
  }

  resumen(): Observable<ResumenTickets> {
    return this.http.get<ResumenTickets>(`${this.url}/resumen`);
  }

  consultarTicket(idTicket: number): Observable<Ticket> {
    return this.http.get<Ticket>(`${this.url}/${idTicket}`);
  }

  atenderTicket(idTicket: number): Observable<Ticket> {
    return this.http.post<Ticket>(`${this.url}/${idTicket}/atender`, null);
  }

  resolverTicket(idTicket: number, comentario: string): Observable<Ticket> {
    return this.http.post<Ticket>(`${this.url}/${idTicket}/resolver`, { comentario });
  }

  escalarTicket(idTicket: number, comentario: string): Observable<Ticket> {
    return this.http.post<Ticket>(`${this.url}/${idTicket}/escalar`, { comentario });
  }
}
