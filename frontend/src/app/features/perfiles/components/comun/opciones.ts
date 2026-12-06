import { Component, input, model } from '@angular/core';

/** Botones de opciones excluyentes (Nivel 1 / Nivel 2, Windows / Unix, Plata / Oro / Platino). */
@Component({
  selector: 'app-opciones',
  template: `
    <div class="selector" role="radiogroup" [attr.aria-label]="etiqueta()">
      @for (opcion of opciones(); track opcion.valor) {
        <button type="button" role="radio" [class.activo]="valor() === opcion.valor"
                [attr.aria-checked]="valor() === opcion.valor" [disabled]="deshabilitado()"
                (click)="valor.set(opcion.valor)">{{ opcion.nombre }}</button>
      }
    </div>
  `,
})
export class Opciones {
  readonly opciones = input.required<{ valor: string; nombre: string }[]>();
  readonly etiqueta = input('');
  readonly deshabilitado = input(false);
  readonly valor = model<string>('');
}
