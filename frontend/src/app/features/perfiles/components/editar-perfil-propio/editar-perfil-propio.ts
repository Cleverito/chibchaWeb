import { Component, OnInit, inject, input, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';

import { leerError } from '../../../../core/modelos/error-respuesta';
import { Icono } from '../../../../shared/components/icono/icono';
import { PerfilDetalle } from '../../modelos/perfil';
import { MiPerfilApiService } from '../../services/mi-perfil-api.service';
import { ModoFormulario } from '../comun/formulario-perfil';
import { FormPerfilPropio } from '../form-perfil-propio/form-perfil-propio';

/** Pantallas "Completa tu perfil" (GDC-01) y "Modificar perfil" (GDC-02) del cliente. */
@Component({
  selector: 'app-editar-perfil-propio',
  imports: [FormPerfilPropio, Icono, RouterLink],
  template: `
    <div class="contenido contenido--angosto">
      @if (perfil(); as p) {
        @if (modo() === 'modificar') {
          <a class="volver" routerLink="/cliente/perfil"><app-icono nombre="atras" [tamano]="16" /> Mi perfil</a>
        }
        <header class="encabezado-pagina">
          <div>
            @if (modo() === 'completar') {
              <h1 class="titulo-pagina">Completa tu perfil</h1>
              <p class="subtitulo-pagina">
                Para empezar a usar ChibchaWeb necesitamos tus datos personales, tu sitio web y un medio de pago.
              </p>
            } @else {
              <h1 class="titulo-pagina">Modificar perfil</h1>
              <p class="subtitulo-pagina">
                Actualiza tus datos. Los cambios en la dirección o la tarjeta se validarán antes de guardarse.
              </p>
            }
          </div>
        </header>
        <app-form-perfil-propio [perfil]="p" [modo]="modo()" />
      } @else if (error(); as mensaje) {
        <div class="vacio">{{ mensaje }}</div>
      }
    </div>
  `,
})
export class EditarPerfilPropio implements OnInit {
  private readonly api = inject(MiPerfilApiService);
  private readonly router = inject(Router);

  readonly modo = input.required<ModoFormulario>();

  protected readonly perfil = signal<PerfilDetalle | null>(null);
  protected readonly error = signal<string | null>(null);

  ngOnInit(): void {
    this.api.consultarPerfil().subscribe({
      next: (perfil) => {
        const pendiente = perfil.estado === 'PENDIENTE_COMPLETAR';
        if (this.modo() === 'completar' && !pendiente) {
          this.router.navigateByUrl('/cliente/perfil');
        } else if (this.modo() === 'modificar' && pendiente) {
          this.router.navigateByUrl('/cliente/completar-perfil');
        } else {
          this.perfil.set(perfil);
        }
      },
      error: (error) => this.error.set(leerError(error).mensaje),
    });
  }
}
