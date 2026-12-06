import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';

import { leerError } from '../../../../core/modelos/error-respuesta';
import { NOMBRE_ROL } from '../../../../core/modelos/rol-usuario';
import { SesionService } from '../../../../core/services/sesion.service';
import { Icono } from '../../../../shared/components/icono/icono';
import { fechaCorta, fechaHora, fechaLarga } from '../../../../shared/util/formato';
import { NOMBRE_ESTADO_PERFIL, NOMBRE_ESTADO_USUARIO, NOMBRE_TIPO_PERFIL, Usuario } from '../../modelos/usuario';
import { UsuarioApiService } from '../../services/usuario-api.service';
import { EliminarUsuario } from '../eliminar-usuario/eliminar-usuario';

/** GDU-03 Consultar usuario: credenciales, rol y estado, y el perfil de negocio asociado. */
@Component({
  selector: 'app-consultar-usuario',
  imports: [EliminarUsuario, Icono, RouterLink],
  templateUrl: './consultar-usuario.html',
})
export class ConsultarUsuario implements OnInit {
  private readonly api = inject(UsuarioApiService);
  private readonly router = inject(Router);
  private readonly sesion = inject(SesionService);

  /** Parámetro :id de la ruta. */
  readonly id = input.required<string>();

  protected readonly usuario = signal<Usuario | null>(null);
  protected readonly error = signal<string | null>(null);
  protected readonly eliminando = signal(false);

  protected readonly esPropia = computed(() => this.usuario()?.idUsuario === this.sesion.actual()?.idUsuario);

  protected readonly nombreRol = NOMBRE_ROL;
  protected readonly nombreTipo = NOMBRE_TIPO_PERFIL;
  protected readonly estadoPerfil = NOMBRE_ESTADO_PERFIL;
  protected readonly estadoUsuario = NOMBRE_ESTADO_USUARIO;
  protected readonly fechaCorta = fechaCorta;
  protected readonly fechaLarga = fechaLarga;
  protected readonly fechaHora = fechaHora;

  ngOnInit(): void {
    this.api.consultarUsuario(Number(this.id())).subscribe({
      next: (usuario) => this.usuario.set(usuario),
      error: (error) => this.error.set(leerError(error).mensaje),
    });
  }

  protected finEliminar(eliminado: boolean): void {
    this.eliminando.set(false);
    if (eliminado) this.router.navigateByUrl('/admin/usuarios');
  }
}
