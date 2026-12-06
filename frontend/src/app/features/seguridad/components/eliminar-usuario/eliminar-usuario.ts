import { Component, computed, inject, input, output, signal } from '@angular/core';

import { leerError } from '../../../../core/modelos/error-respuesta';
import { NOMBRE_ROL } from '../../../../core/modelos/rol-usuario';
import { Modal } from '../../../../shared/components/modal/modal';
import { Icono } from '../../../../shared/components/icono/icono';
import { fechaHora } from '../../../../shared/util/formato';
import { NOMBRE_ESTADO_PERFIL, NOMBRE_ESTADO_USUARIO, Usuario, UsuarioEliminado } from '../../modelos/usuario';
import { UsuarioApiService } from '../../services/usuario-api.service';

/**
 * GDU-04 Eliminar usuario: pide confirmación, elimina la cuenta con su
 * perfil de negocio y muestra el resultado. Se usa desde la tabla y desde
 * la pantalla Consultar usuario.
 */
@Component({
  selector: 'app-eliminar-usuario',
  imports: [Icono, Modal],
  template: `
    @if (eliminado(); as e) {
      <app-modal tipo="exito" titulo="Usuario eliminado" (aceptar)="terminado.emit(true)">
        <p class="modal-mensaje">
          La cuenta <strong>{{ e.correo }}</strong>
          {{ usuario().perfil ? 'y su perfil de negocio fueron eliminados' : 'fue eliminada' }} del sistema.
        </p>
        <div class="modal-filas">
          <div><span>Sesiones invalidadas</span><strong>{{ e.sesionesInvalidadas }}</strong></div>
          <div><span>Registro en el historial</span><strong>{{ fecha(e.fechaRegistro) }}</strong></div>
        </div>
      </app-modal>
    } @else if (error(); as mensaje) {
      <app-modal tipo="alerta" titulo="No se pudo eliminar el usuario" (aceptar)="terminado.emit(false)">
        <p class="modal-mensaje">{{ mensaje }}</p>
      </app-modal>
    } @else {
      <app-modal tipo="confirmar" [titulo]="'¿Eliminar definitivamente la cuenta ' + usuario().correo + '?'"
                 textoAceptar="Eliminar definitivamente" (aceptar)="eliminar()" (cancelar)="terminado.emit(false)">
        <div class="modal-filas">
          <div><span>Rol</span><strong>{{ nombreRol[usuario().rol] }}</strong></div>
          <div><span>Perfil asociado</span><strong>{{ perfil() }}</strong></div>
          <div>
            <span>Estado de la cuenta</span>
            <span class="insignia insignia--chica" [class.insignia--contorno]="usuario().estado !== 'ACTIVO'">
              {{ estadoUsuario[usuario().estado] }}
            </span>
          </div>
        </div>
        <p class="modal-aviso">
          <app-icono nombre="info" [tamano]="14" />
          <span>
            Se eliminarán <strong>la cuenta de usuario{{ usuario().perfil ? ' y su perfil de negocio' : '' }}</strong>,
            y se cerrarán sus sesiones. <strong>Esta acción no se puede deshacer.</strong>
          </span>
        </p>
      </app-modal>
    }
  `,
  styles: `
    .insignia--chica { height: 26px; font-size: 13px; }
    .modal-aviso app-icono { margin-top: 3px; }
  `,
})
export class EliminarUsuario {
  private readonly api = inject(UsuarioApiService);

  readonly usuario = input.required<Usuario>();
  /** true si la cuenta se eliminó; false si se canceló o falló. */
  readonly terminado = output<boolean>();

  protected readonly eliminado = signal<UsuarioEliminado | null>(null);
  protected readonly error = signal<string | null>(null);
  private enviando = false;

  protected readonly nombreRol = NOMBRE_ROL;
  protected readonly estadoUsuario = NOMBRE_ESTADO_USUARIO;
  protected readonly fecha = fechaHora;

  protected readonly perfil = computed(() => {
    const perfil = this.usuario().perfil;
    if (!perfil) return 'Sin perfil de negocio';
    const estado = NOMBRE_ESTADO_PERFIL[perfil.estado].toLowerCase();
    return perfil.titular ? `${perfil.titular} · ${estado}` : estado.charAt(0).toUpperCase() + estado.slice(1);
  });

  protected eliminar(): void {
    if (this.enviando) return;
    this.enviando = true;
    this.api.eliminarUsuario(this.usuario().idUsuario).subscribe({
      next: (respuesta) => this.eliminado.set(respuesta),
      error: (error) => this.error.set(leerError(error).mensaje),
    });
  }
}
