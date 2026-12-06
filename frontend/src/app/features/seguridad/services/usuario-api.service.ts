import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../../environments/environment';
import { RolUsuario } from '../../../core/modelos/rol-usuario';
import {
  ModificarUsuario,
  RegistrarUsuario,
  ResumenUsuarios,
  Usuario,
  UsuarioCreado,
  UsuarioEliminado,
} from '../modelos/usuario';

/** Llamadas a /api/usuarios: gestión de usuarios del administrador (GDU-01..04). */
@Injectable({ providedIn: 'root' })
export class UsuarioApiService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/usuarios`;

  listarUsuarios(texto = '', rol: RolUsuario | '' = ''): Observable<Usuario[]> {
    let params = new HttpParams();
    if (texto.trim()) params = params.set('texto', texto.trim());
    if (rol) params = params.set('rol', rol);
    return this.http.get<Usuario[]>(this.url, { params });
  }

  resumen(): Observable<ResumenUsuarios> {
    return this.http.get<ResumenUsuarios>(`${this.url}/resumen`);
  }

  consultarUsuario(idUsuario: number): Observable<Usuario> {
    return this.http.get<Usuario>(`${this.url}/${idUsuario}`);
  }

  registrarUsuario(datos: RegistrarUsuario): Observable<UsuarioCreado> {
    return this.http.post<UsuarioCreado>(this.url, datos);
  }

  modificarUsuario(idUsuario: number, datos: ModificarUsuario): Observable<void> {
    return this.http.put<void>(`${this.url}/${idUsuario}`, datos);
  }

  eliminarUsuario(idUsuario: number): Observable<UsuarioEliminado> {
    return this.http.delete<UsuarioEliminado>(`${this.url}/${idUsuario}`);
  }
}
