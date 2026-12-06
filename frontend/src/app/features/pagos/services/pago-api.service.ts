import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../../environments/environment';
import { Monto, ResultadoPago } from '../modelos/pago';

/** Llamadas a /api/pagos. No envían idPerfil: el backend lo saca del token. */
@Injectable({ providedIn: 'root' })
export class PagoApiService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/pagos`;

  consultarMontoHosting(): Observable<Monto> {
    return this.http.get<Monto>(`${this.url}/hosting`);
  }

  pagarHosting(): Observable<ResultadoPago> {
    return this.http.post<ResultadoPago>(`${this.url}/hosting`, null);
  }

  consultarMontoDominios(): Observable<Monto> {
    return this.http.get<Monto>(`${this.url}/dominios`);
  }

  pagarDominios(): Observable<ResultadoPago> {
    return this.http.post<ResultadoPago>(`${this.url}/dominios`, null);
  }
}
