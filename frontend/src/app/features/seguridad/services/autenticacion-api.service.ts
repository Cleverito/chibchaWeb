import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../../environments/environment';
import { Sesion } from '../../../core/modelos/sesion';

/**
 * Llamadas a /api/auth: iniciar sesión (AUTH-01/02) y recuperar la
 * contraseña (AUTH-03). No guarda nada; la sesión la guarda SesionService.
 */
@Injectable({ providedIn: 'root' })
export class AutenticacionApiService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/auth`;

  iniciarSesion(correo: string, contrasena: string): Observable<Sesion> {
    return this.http.post<Sesion>(`${this.url}/iniciar-sesion`, { correo, contrasena });
  }

  solicitarRecuperacion(correo: string): Observable<void> {
    return this.http.post<void>(`${this.url}/recuperacion/solicitar`, { correo });
  }

  verificarCodigo(correo: string, codigo: string): Observable<void> {
    return this.http.post<void>(`${this.url}/recuperacion/verificar`, { correo, codigo });
  }

  restablecerContrasena(correo: string, codigo: string, nuevaContrasena: string): Observable<void> {
    return this.http.post<void>(`${this.url}/recuperacion/restablecer`, { correo, codigo, nuevaContrasena });
  }
}
