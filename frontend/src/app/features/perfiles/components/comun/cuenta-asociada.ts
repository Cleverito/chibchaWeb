import { Component, input } from '@angular/core';

import { NOMBRE_ROL } from '../../../../core/modelos/rol-usuario';
import { fechaCorta } from '../../../../shared/util/formato';
import { PerfilDetalle } from '../../modelos/perfil';

/** Tarjeta "Cuenta de usuario asociada" de los formularios para completar un perfil. */
@Component({
  selector: 'app-cuenta-asociada',
  template: `
    <section class="tarjeta">
      <span class="rotulo">Cuenta de usuario asociada</span>
      <dl class="lista-datos">
        <div class="dato"><dt>Usuario</dt><dd>{{ perfil().cuenta.correo }}</dd></div>
        <div class="dato"><dt>Rol</dt><dd>{{ nombreRol[perfil().cuenta.rol] }}</dd></div>
        <div class="dato">
          <dt>Creada por</dt>
          <dd>Administrador del sistema · {{ fecha(perfil().cuenta.fechaCreacion) }}</dd>
        </div>
        <div class="dato">
          <dt>Estado del perfil</dt>
          <dd><span class="insignia insignia--punteada insignia--chica">Por completar</span></dd>
        </div>
      </dl>
    </section>
  `,
})
export class CuentaAsociada {
  readonly perfil = input.required<PerfilDetalle>();
  protected readonly nombreRol = NOMBRE_ROL;
  protected readonly fecha = fechaCorta;
}
