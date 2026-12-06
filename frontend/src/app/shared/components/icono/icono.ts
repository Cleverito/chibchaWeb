import { Component, input } from '@angular/core';

/** Íconos de línea usados en los mockups (mismo trazo en todos). */
export type NombreIcono =
  | 'alerta' | 'candado' | 'cheque' | 'equis' | 'info' | 'mas' | 'persona'
  | 'servidor' | 'flechas' | 'lapiz' | 'lupa' | 'atras' | 'salir' | 'globo' | 'tarjeta' | 'soporte';

@Component({
  selector: 'app-icono',
  template: `
    <svg [attr.width]="tamano()" [attr.height]="tamano()" viewBox="0 0 24 24" fill="none" stroke="currentColor"
         [attr.stroke-width]="trazo()" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
      @switch (nombre()) {
        @case ('alerta') { <circle cx="12" cy="12" r="9" /><line x1="12" y1="7.5" x2="12" y2="12.5" /><line x1="12" y1="16" x2="12.01" y2="16" /> }
        @case ('candado') { <rect x="5" y="11" width="14" height="10" rx="2" /><path d="M8 11V8a4 4 0 0 1 8 0v3" /> }
        @case ('cheque') { <polyline points="20 6 9 17 4 12" /> }
        @case ('equis') { <line x1="18" y1="6" x2="6" y2="18" /><line x1="6" y1="6" x2="18" y2="18" /> }
        @case ('info') { <circle cx="12" cy="12" r="9" /><line x1="12" y1="11" x2="12" y2="16.5" /><line x1="12" y1="7.5" x2="12.01" y2="7.5" /> }
        @case ('mas') { <line x1="12" y1="5" x2="12" y2="19" /><line x1="5" y1="12" x2="19" y2="12" /> }
        @case ('persona') { <circle cx="12" cy="8" r="4" /><path d="M5 21v-1a6 6 0 0 1 6-6h2a6 6 0 0 1 6 6v1" /> }
        @case ('servidor') { <rect x="4" y="4" width="16" height="7" rx="2" /><rect x="4" y="13" width="16" height="7" rx="2" /><line x1="8" y1="7.5" x2="8.01" y2="7.5" /><line x1="8" y1="16.5" x2="8.01" y2="16.5" /> }
        @case ('flechas') { <polyline points="17 2 21 6 17 10" /><path d="M3 12v-2a4 4 0 0 1 4-4h14" /><polyline points="7 22 3 18 7 14" /><path d="M21 12v2a4 4 0 0 1-4 4H3" /> }
        @case ('lapiz') { <path d="M12 20h9" /><path d="M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4Z" /> }
        @case ('lupa') { <circle cx="11" cy="11" r="7" /><line x1="21" y1="21" x2="16.65" y2="16.65" /> }
        @case ('atras') { <polyline points="15 18 9 12 15 6" /> }
        @case ('salir') { <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4" /><polyline points="16 17 21 12 16 7" /><line x1="21" y1="12" x2="9" y2="12" /> }
        @case ('globo') { <circle cx="12" cy="12" r="9" /><line x1="3" y1="12" x2="21" y2="12" /><path d="M12 3a14 14 0 0 1 0 18a14 14 0 0 1 0-18" /> }
        @case ('tarjeta') { <rect x="3" y="5" width="18" height="14" rx="2" /><line x1="3" y1="10" x2="21" y2="10" /> }
        @case ('soporte') { <circle cx="12" cy="12" r="9" /><circle cx="12" cy="12" r="4" /><line x1="5.6" y1="5.6" x2="9.2" y2="9.2" /><line x1="14.8" y1="14.8" x2="18.4" y2="18.4" /><line x1="14.8" y1="9.2" x2="18.4" y2="5.6" /><line x1="5.6" y1="18.4" x2="9.2" y2="14.8" /> }
      }
    </svg>
  `,
  styles: `:host { display: inline-flex; }`,
})
export class Icono {
  readonly nombre = input.required<NombreIcono>();
  readonly tamano = input(20);
  readonly trazo = input(1.75);
}
