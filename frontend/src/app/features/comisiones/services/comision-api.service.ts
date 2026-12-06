import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../../environments/environment';
import { ChequesGenerados, ComisionesPeriodo, ResumenComisiones } from '../modelos/comision';

/** Llamadas a /api/comisiones. El periodo va como "2026-10"; el empleado sale del token. */
@Injectable({ providedIn: 'root' })
export class ComisionApiService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/comisiones`;

  consultarComisiones(periodo: string): Observable<ComisionesPeriodo> {
    return this.http.get<ComisionesPeriodo>(this.url, { params: new HttpParams().set('periodo', periodo) });
  }

  generarChequesPeriodo(periodo: string): Observable<ChequesGenerados> {
    return this.http.post<ChequesGenerados>(`${this.url}/cheques`, null, { params: new HttpParams().set('periodo', periodo) });
  }

  resumen(): Observable<ResumenComisiones> {
    return this.http.get<ResumenComisiones>(`${this.url}/resumen`);
  }
}
