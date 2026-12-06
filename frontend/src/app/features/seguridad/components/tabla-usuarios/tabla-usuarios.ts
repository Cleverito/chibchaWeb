import { Component, inject, input, output } from '@angular/core';
import { RouterLink } from '@angular/router';

import { NOMBRE_ROL } from '../../../../core/modelos/rol-usuario';
import { SesionService } from '../../../../core/services/sesion.service';
import { fechaCorta } from '../../../../shared/util/formato';
import { NOMBRE_ESTADO_PERFIL, NOMBRE_ESTADO_USUARIO, Usuario } from '../../modelos/usuario';

/**
 * Tabla de cuentas de usuario del panel del administrador y de Gestión de
 * usuarios: USUARIO, ROL, PERFIL, ESTADO, CREADO y las acciones
 * Consultar · Modificar · Eliminar.
 */
@Component({
  selector: 'app-tabla-usuarios',
  imports: [RouterLink],
  template: `
    <table class="tabla">
      <thead>
        <tr>
          <th>Usuario</th>
          <th>Rol</th>
          <th>Perfil</th>
          <th>Estado</th>
          <th>Creado</th>
          <th><span class="oculto">Acciones</span></th>
        </tr>
      </thead>
      <tbody>
        @for (usuario of usuarios(); track usuario.idUsuario) {
          <tr>
            <td class="destacado">{{ usuario.correo }}</td>
            <td>{{ nombreRol[usuario.rol] }}</td>
            <td>{{ usuario.perfil ? estadoPerfil[usuario.perfil.estado] : '—' }}</td>
            <td>
              <span class="insignia" [class.insignia--contorno]="usuario.estado !== 'ACTIVO'">
                {{ estadoUsuario[usuario.estado] }}
              </span>
            </td>
            <td>{{ fecha(usuario.fechaCreacion) }}</td>
            <td class="enlaces">
              <a [routerLink]="['/admin/usuarios', usuario.idUsuario]">Consultar</a>
              @if (usuario.idUsuario !== idPropio) {
                <a [routerLink]="['/admin/usuarios', usuario.idUsuario, 'modificar']">Modificar</a>
                <a (click)="eliminar.emit(usuario)" (keydown.enter)="eliminar.emit(usuario)" tabindex="0">Eliminar</a>
              }
            </td>
          </tr>
        } @empty {
          <tr>
            <td colspan="6" class="sin-resultados">No hay cuentas de usuario que coincidan con la búsqueda.</td>
          </tr>
        }
      </tbody>
    </table>
  `,
  styles: `
    th:nth-child(1) { width: 27%; }
    th:nth-child(2) { width: 14.5%; }
    th:nth-child(3) { width: 12.5%; }
    th:nth-child(4) { width: 12%; }
    .oculto { position: absolute; width: 1px; height: 1px; overflow: hidden; clip: rect(0 0 0 0); }
    .sin-resultados { color: var(--texto-suave); text-align: center; }
  `,
})
export class TablaUsuarios {
  readonly usuarios = input.required<Usuario[]>();
  readonly eliminar = output<Usuario>();

  /** El administrador no puede modificar ni eliminar su propia cuenta. */
  protected readonly idPropio = inject(SesionService).actual()?.idUsuario;
  protected readonly nombreRol = NOMBRE_ROL;
  protected readonly estadoPerfil = NOMBRE_ESTADO_PERFIL;
  protected readonly estadoUsuario = NOMBRE_ESTADO_USUARIO;
  protected readonly fecha = fechaCorta;
}
