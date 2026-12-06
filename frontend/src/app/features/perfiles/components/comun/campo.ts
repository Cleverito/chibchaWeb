import { Component, input } from '@angular/core';

import { Icono } from '../../../../shared/components/icono/icono';

/**
 * Un campo de formulario: etiqueta, control (proyectado), mensaje de error
 * y "Valor anterior". Usa las clases globales .campo de styles.css.
 */
@Component({
  selector: 'app-campo',
  host: {
    class: 'campo',
    '[class.con-error]': 'error()',
    '[class.campo--completo]': 'completo()',
  },
  template: `
    <label [attr.for]="para() || null">{{ etiqueta() }}</label>
    <ng-content />
    @if (error(); as e) {
      <span class="error-campo">{{ e }}</span>
    } @else if (anterior(); as a) {
      <span class="ayuda">Valor anterior: {{ a }}</span>
    } @else if (ayuda()) {
      <span class="ayuda">{{ ayuda() }}</span>
    }
  `,
})
export class Campo {
  readonly etiqueta = input.required<string>();
  readonly para = input('');
  readonly error = input<string | null>(null);
  readonly anterior = input<string | null>(null);
  readonly ayuda = input('');
  readonly completo = input(false);
}

/** Campo que no se puede editar: fondo gris con candado (documento al modificar, categoría, ...). */
@Component({
  selector: 'app-bloqueado',
  imports: [Icono],
  template: `
    <div class="control">
      <input type="text" disabled [id]="id() || null" [value]="valor()" />
      <app-icono class="candado-campo" nombre="candado" [tamano]="18" />
    </div>
  `,
})
export class Bloqueado {
  readonly valor = input.required<string>();
  readonly id = input('');
}
