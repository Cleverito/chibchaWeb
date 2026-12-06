import { Component, ElementRef, input, model, viewChild } from '@angular/core';

import { fechaLarga } from '../../../../shared/util/formato';

/**
 * Campo de fecha que se ve como en los mockups ("3 de noviembre de 2026")
 * sin depender del formato del navegador; al hacer clic abre el calendario.
 */
@Component({
  selector: 'app-fecha',
  template: `
    <div class="control">
      <input type="text" readonly [id]="id() || null" [value]="texto()" (click)="abrir()" (keydown.enter)="abrir()"
             (keydown.space)="abrir()" class="fecha-visible" />
      <input #calendario type="date" class="calendario" tabindex="-1" aria-hidden="true" [value]="valor()"
             (input)="valor.set($any($event.target).value)" />
    </div>
  `,
  styles: `
    .fecha-visible { cursor: pointer; }
    .calendario { position: absolute; bottom: 0; left: 0; width: 1px; height: 1px; opacity: 0; pointer-events: none; }
  `,
})
export class Fecha {
  readonly id = input('');
  /** "2026-11-03" */
  readonly valor = model('');
  private readonly calendario = viewChild.required<ElementRef<HTMLInputElement>>('calendario');

  protected texto(): string {
    return this.valor() ? fechaLarga(this.valor()) : '';
  }

  protected abrir(): void {
    const campo = this.calendario().nativeElement;
    try {
      campo.showPicker();
    } catch {
      campo.focus();
    }
  }
}
